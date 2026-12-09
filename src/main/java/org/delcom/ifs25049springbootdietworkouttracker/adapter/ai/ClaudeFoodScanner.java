package org.delcom.ifs25049springbootdietworkouttracker.adapter.ai;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ScannedFoodItem;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ScanException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.port.IFoodScanner;

/**
 * Memindai foto makanan memakai API LLM kampus (OpenAI-compatible dengan kemampuan membaca gambar).
 * Hasilnya adalah perkiraan, bukan pengukuran gizi yang pasti.
 */
public class ClaudeFoodScanner implements IFoodScanner {
    static final String ENDPOINT = "https://delcom.org/api/v1/chat/completions";
    static final int MAX_IMAGE_BYTES = 4 * 1024 * 1024;
    private static final Set<String> SUPPORTED_TYPES = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");

    static final String PROMPT = "Kamu adalah ahli gizi. Identifikasi setiap item makanan atau minuman yang "
            + "terlihat pada foto dan perkirakan kalori (kkal) untuk porsi yang terlihat. "
            + "Balas HANYA dengan satu baris per item dengan format: nama|kkal|porsi. "
            + "Gunakan nama berbahasa Indonesia, kkal berupa bilangan bulat, dan porsi singkat "
            + "(contoh: 2 butir). Jangan menulis kalimat lain. "
            + "Jika tidak ada makanan pada foto, balas persis: TIDAK ADA";

    private final String apiKey;
    private final String model;
    private final HttpTransport transport;

    public ClaudeFoodScanner(String apiKey, String model, HttpTransport transport) {
        this.apiKey = apiKey;
        this.model = model;
        this.transport = transport;
    }

    @Override
    public boolean isAvailable() {
        return apiKey != null && !apiKey.isBlank();
    }

    @Override
    public List<ScannedFoodItem> scan(byte[] image, String mimeType) throws ScanException {
        if (!isAvailable()) {
            throw new ScanException("Pemindaian foto belum dikonfigurasi. Isi LLM_API_KEY pada file .env.");
        }
        if (mimeType == null || !SUPPORTED_TYPES.contains(mimeType)) {
            throw new ScanException("Format foto tidak didukung. Gunakan JPG, PNG, atau WebP.");
        }
        if (image.length > MAX_IMAGE_BYTES) {
            throw new ScanException("Ukuran foto terlalu besar (maksimal 4 MB).");
        }

        HttpTransport.Response response;
        try {
            response = transport.post(ENDPOINT, Map.of(
                    "Authorization", "Bearer " + apiKey,
                    "Content-Type", "application/json"), buildBody(image, mimeType));
        } catch (IOException ex) {
            throw new ScanException("Gagal menghubungi layanan pemindai: " + ex.getMessage(), ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ScanException("Pemindaian dibatalkan", ex);
        }

        String text = extractText(response);
        List<ScannedFoodItem> items = parseItems(text);
        if (items.isEmpty()) {
            throw new ScanException("Tidak ada makanan yang terdeteksi pada foto.");
        }
        return items;
    }

    String buildBody(byte[] image, String mimeType) {
        String data = Base64.getEncoder().encodeToString(image);
        String imageUrl = "data:" + mimeType + ";base64," + data;
        return "{\"model\":\"" + escape(model) + "\",\"max_tokens\":600,\"messages\":[{\"role\":\"user\","
                + "\"content\":[{\"type\":\"text\",\"text\":\"" + escape(PROMPT) + "\"},"
                + "{\"type\":\"image_url\",\"image_url\":{\"url\":\"" + imageUrl + "\"}}]}]}";
    }

    static String extractText(HttpTransport.Response response) throws ScanException {
        Object root;
        try {
            root = MiniJson.parse(response.body());
        } catch (IllegalArgumentException ex) {
            throw new ScanException("Respons pemindai tidak dapat dibaca (status " + response.status() + ")", ex);
        }
        if (!(root instanceof Map<?, ?> map)) {
            throw new ScanException("Respons pemindai tidak valid");
        }
        if (response.status() != 200) {
            Object error = map.get("error");
            String message = error instanceof Map<?, ?> errorMap && errorMap.get("message") instanceof String text
                    ? text : "status " + response.status();
            throw new ScanException("Pemindai menolak permintaan: " + message);
        }
        Object choices = map.get("choices");
        if (choices instanceof List<?> list && !list.isEmpty()
                && list.get(0) instanceof Map<?, ?> first
                && first.get("message") instanceof Map<?, ?> msg
                && msg.get("content") instanceof String text) {
            return text;
        }
        throw new ScanException("Respons pemindai kosong");
    }

    /** Mengubah baris nama|kkal|porsi menjadi daftar item; baris yang tidak valid diabaikan. */
    static List<ScannedFoodItem> parseItems(String text) {
        List<ScannedFoodItem> items = new ArrayList<>();
        for (String line : text.split("\\R")) {
            String[] parts = line.split("\\|");
            if (parts.length < 2 || parts[0].isBlank()) {
                continue;
            }
            String digits = parts[1].replaceAll("[^0-9]", "");
            if (digits.isEmpty() || digits.length() > 5) {
                continue;
            }
            int calories = Integer.parseInt(digits);
            if (calories < 1 || calories > 5000) {
                continue;
            }
            String name = parts[0].trim();
            if (name.length() > 100) {
                name = name.substring(0, 100);
            }
            String portion = parts.length > 2 ? parts[2].trim() : "";
            items.add(new ScannedFoodItem(name, calories, portion));
        }
        return items;
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
}
