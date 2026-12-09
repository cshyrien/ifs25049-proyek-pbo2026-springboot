package org.delcom.ifs25049springbootdietworkouttracker.adapter.ai;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ScannedFoodItem;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ScanException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClaudeFoodScannerTest {

    private static final String OK_BODY = "{\"choices\":[{\"message\":{\"content\":"
            + "\"Telur rebus|155|2 butir\\nBayam tumis|40 kkal|1 mangkuk\\nrusak\\n|10|x\\nBakso|abc|1\\n"
            + "Banyak|99999|1\\nNol|0|1\\nRoti|120\"}}]}";

    private ClaudeFoodScanner scanner(HttpTransport transport) {
        return new ClaudeFoodScanner("kunci", "model-uji", transport);
    }

    private HttpTransport respond(int status, String body) {
        return (url, headers, payload) -> new HttpTransport.Response(status, body);
    }

    @Test
    void availability() {
        assertTrue(scanner(respond(200, "{}")).isAvailable());
        assertFalse(new ClaudeFoodScanner("", "m", respond(200, "{}")).isAvailable());
        assertFalse(new ClaudeFoodScanner(null, "m", respond(200, "{}")).isAvailable());
        assertFalse(new ClaudeFoodScanner("  ", "m", respond(200, "{}")).isAvailable());
    }

    @Test
    void scansAndParsesItems() throws Exception {
        String[] captured = new String[3];
        HttpTransport transport = (url, headers, payload) -> {
            captured[0] = url;
            captured[1] = headers.get("Authorization");
            captured[2] = payload;
            return new HttpTransport.Response(200, OK_BODY);
        };

        List<ScannedFoodItem> items = scanner(transport).scan(new byte[] {1, 2, 3}, "image/jpeg");

        assertEquals(3, items.size());
        assertEquals(new ScannedFoodItem("Telur rebus", 155, "2 butir"), items.get(0));
        assertEquals(new ScannedFoodItem("Bayam tumis", 40, "1 mangkuk"), items.get(1));
        assertEquals(new ScannedFoodItem("Roti", 120, ""), items.get(2));
        assertEquals(ClaudeFoodScanner.ENDPOINT, captured[0]);
        assertEquals("Bearer kunci", captured[1]);
        assertTrue(captured[2].contains("\"model\":\"model-uji\""));
        assertTrue(captured[2].contains("AQID"));
        assertTrue(captured[2].contains("data:image/jpeg;base64,"));
        assertTrue(captured[2].contains("nama|kkal|porsi"));
    }

    @Test
    void requestBodyIsValidJson() {
        String body = scanner(respond(200, "{}")).buildBody(new byte[] {9}, "image/png");
        Object parsed = MiniJson.parse(body);
        assertTrue(parsed instanceof Map<?, ?>);
    }

    @Test
    void longNamesAreTruncated() {
        String name = "x".repeat(150);
        List<ScannedFoodItem> items = ClaudeFoodScanner.parseItems(name + "|50|1");
        assertEquals(100, items.get(0).name().length());
    }

    @Test
    void rejectsBadInputsBeforeCalling() {
        ClaudeFoodScanner noKey = new ClaudeFoodScanner("", "m", respond(200, OK_BODY));
        assertThrows(ScanException.class, () -> noKey.scan(new byte[] {1}, "image/jpeg"));
        assertThrows(ScanException.class, () -> scanner(respond(200, OK_BODY)).scan(new byte[] {1}, "text/plain"));
        assertThrows(ScanException.class, () -> scanner(respond(200, OK_BODY)).scan(new byte[] {1}, null));
        byte[] huge = new byte[ClaudeFoodScanner.MAX_IMAGE_BYTES + 1];
        assertThrows(ScanException.class, () -> scanner(respond(200, OK_BODY)).scan(huge, "image/png"));
    }

    @Test
    void reportsTransportFailures() {
        HttpTransport io = (url, headers, payload) -> {
            throw new IOException("putus");
        };
        ScanException ex = assertThrows(ScanException.class, () -> scanner(io).scan(new byte[] {1}, "image/png"));
        assertTrue(ex.getMessage().contains("putus"));

        HttpTransport interrupted = (url, headers, payload) -> {
            throw new InterruptedException("stop");
        };
        assertThrows(ScanException.class, () -> scanner(interrupted).scan(new byte[] {1}, "image/png"));
        assertTrue(Thread.interrupted());
    }

    @Test
    void reportsApiErrors() {
        String error = "{\"type\":\"error\",\"error\":{\"message\":\"kunci salah\"}}";
        ScanException ex = assertThrows(ScanException.class,
                () -> scanner(respond(401, error)).scan(new byte[] {1}, "image/png"));
        assertTrue(ex.getMessage().contains("kunci salah"));

        ScanException plain = assertThrows(ScanException.class,
                () -> scanner(respond(500, "{}")).scan(new byte[] {1}, "image/png"));
        assertTrue(plain.getMessage().contains("500"));

        assertThrows(ScanException.class, () -> scanner(respond(200, "bukan json")).scan(new byte[] {1}, "image/png"));
        assertThrows(ScanException.class, () -> scanner(respond(200, "[1]")).scan(new byte[] {1}, "image/png"));
        assertThrows(ScanException.class, () -> scanner(respond(200, "{\"choices\":[]}")).scan(new byte[] {1}, "image/png"));
        assertThrows(ScanException.class, () -> scanner(respond(200, "{\"choices\":[1]}")).scan(new byte[] {1}, "image/png"));
        assertThrows(ScanException.class, () -> scanner(respond(200, "{\"choices\":[{\"message\":{}}]}")).scan(new byte[] {1}, "image/png"));
    }

    @Test
    void noFoodDetected() {
        String none = "{\"choices\":[{\"message\":{\"content\":\"TIDAK ADA\"}}]}";
        ScanException ex = assertThrows(ScanException.class,
                () -> scanner(respond(200, none)).scan(new byte[] {1}, "image/png"));
        assertTrue(ex.getMessage().contains("Tidak ada makanan"));
    }

    @Test
    void noopScannerIsUnavailable() {
        NoopFoodScanner noop = new NoopFoodScanner();
        assertFalse(noop.isAvailable());
        assertThrows(ScanException.class, () -> noop.scan(new byte[] {1}, "image/png"));
    }
}
