package org.delcom.ifs25049springbootdietworkouttracker.adapter.security;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Menandatangani nilai cookie sesi dengan HMAC-SHA256 agar ID pengguna tidak bisa dipalsukan.
 * Bila rahasia tidak diisi, kunci acak dibuat saat aplikasi mulai (sesi cookie hilang saat restart).
 */
public class CookieSigner {
    private static final String ALGORITHM = "HmacSHA256";
    private final byte[] key;

    public CookieSigner(String secret) {
        if (secret == null || secret.isBlank()) {
            byte[] random = new byte[32];
            new SecureRandom().nextBytes(random);
            this.key = random;
        } else {
            this.key = secret.getBytes(StandardCharsets.UTF_8);
        }
    }

    /** Nilai cookie berbentuk {@code id.tandaTangan}. */
    public String sign(int userId) {
        return userId + "." + signature(String.valueOf(userId));
    }

    /** ID pengguna bila tanda tangan sah; {@code null} bila cookie rusak atau dipalsukan. */
    public Integer verify(String cookieValue) {
        if (cookieValue == null) {
            return null;
        }
        int dot = cookieValue.indexOf('.');
        if (dot <= 0) {
            return null;
        }
        String idPart = cookieValue.substring(0, dot);
        String given = cookieValue.substring(dot + 1);
        String expected = signature(idPart);
        boolean valid = MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), given.getBytes(StandardCharsets.UTF_8));
        if (!valid) {
            return null;
        }
        try {
            return Integer.valueOf(idPart);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String signature(String payload) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(new SecretKeySpec(key, ALGORITHM));
            byte[] digest = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("HMAC-SHA256 tidak tersedia", ex);
        }
    }
}
