package org.delcom.ifs25049springbootdietworkouttracker.adapter.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CookieSignerTest {

    @Test
    void signedValueVerifies() {
        CookieSigner signer = new CookieSigner("rahasia-uji");
        String value = signer.sign(42);
        assertTrue(value.startsWith("42."));
        assertEquals(42, (int) signer.verify(value));
    }

    @Test
    void forgedOrBrokenValuesAreRejected() {
        CookieSigner signer = new CookieSigner("rahasia-uji");
        assertNull(signer.verify(null));
        assertNull(signer.verify("42"));
        assertNull(signer.verify(".abc"));
        assertNull(signer.verify("1.palsu"));
        assertNull(signer.verify("1"));
        String valid = signer.sign(1);
        String forged = "2" + valid.substring(1);
        assertNull(signer.verify(forged));
    }

    @Test
    void nonNumericIdWithValidSignatureIsRejected() {
        CookieSigner signer = new CookieSigner("rahasia-uji");
        String signature = signer.sign(5).substring(2);
        // tanda tangan untuk "5" tidak berlaku untuk "abc"
        assertNull(signer.verify("abc." + signature));
    }

    @Test
    void differentSecretsDoNotMatch() {
        String value = new CookieSigner("satu").sign(7);
        assertNull(new CookieSigner("dua").verify(value));
    }

    @Test
    void blankSecretGeneratesRandomKey() {
        CookieSigner first = new CookieSigner("");
        CookieSigner second = new CookieSigner(null);
        assertEquals(3, (int) first.verify(first.sign(3)));
        assertNotEquals(first.sign(3), second.sign(3));
    }
}
