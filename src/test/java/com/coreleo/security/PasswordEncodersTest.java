package com.coreleo.security;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

@SuppressWarnings("deprecation")
class PasswordEncodersTest {

    // RFC 6070 test vector: PBKDF2-HMAC-SHA1, password "password", salt "salt", 4096 iterations, 20 bytes
    private static final String RFC6070_4096 = "4b007901b765489abead49d926f721d065a429c1";
    private static final String SALT_HEX = "73616c74";

    @Test
    void passwordHashMatchesTheRfc6070Vector() throws Exception {
        final String stored = "4096:" + SALT_HEX + ":" + RFC6070_4096;
        assertTrue(PasswordHash.validatePassword("password", stored));
        assertTrue(PasswordHash.validatePassword("password".toCharArray(), stored));
        assertFalse(PasswordHash.validatePassword("Password", stored));
        assertFalse(PasswordHash.validatePassword("", stored));
    }

    @Test
    void createdHashesHaveIterationSaltAndHash() throws Exception {
        final String hash = PasswordHash.createHash("secret", 10);
        final String[] parts = hash.split(":");
        assertEquals(3, parts.length);
        assertEquals("10", parts[0]);
        assertEquals(PasswordHash.SALT_BYTE_SIZE * 2, parts[1].length());
        assertEquals(PasswordHash.HASH_BYTE_SIZE * 2, parts[2].length());
        assertTrue(PasswordHash.validatePassword("secret", hash));
        assertFalse(PasswordHash.validatePassword("secreT", hash));
        // each hash gets its own salt
        assertNotEquals(hash, PasswordHash.createHash("secret", 10));
        assertTrue(PasswordHash.validatePassword("secret", PasswordHash.createHash("secret".toCharArray(), 10)));
    }

    @Test
    void malformedStoredHashesAreRejected() {
        assertThrows(RuntimeException.class, () -> PasswordHash.validatePassword("x", "not-a-hash"));
        assertThrows(RuntimeException.class, () -> PasswordHash.validatePassword("x", "abc:00:00"));
        assertThrows(RuntimeException.class, () -> PasswordHash.validatePassword("x", "10:00"));
    }

    @Test
    void encoderRoundTripsAndPrefersItsIterationCount() throws Exception {
        final PBKDF2PasswordEncoder2 encoder = new PBKDF2PasswordEncoder2(5);
        final String hash = encoder.encode("p\r\nassw0Rd!");
        assertTrue(hash.startsWith("5:"));
        assertTrue(encoder.matches("p\r\nassw0Rd!", hash));
        assertFalse(encoder.matches("other", hash));
        // a different encoder instance still checks it, because the count is stored in the hash
        assertTrue(new PBKDF2PasswordEncoder2().matches("p\r\nassw0Rd!", hash));
        assertTrue(new PBKDF2PasswordEncoder2().encode("x").startsWith("1000:"));
        assertTrue(encoder.matches(new StringBuilder("abc"), encoder.encode(new StringBuilder("abc"))));
    }

    @Test
    void encoderMainRunsItsSelfTest() {
        final PrintStream saved = System.out;
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        try {
            PBKDF2PasswordEncoder2.main(new String[0]);
        } finally {
            System.setOut(saved);
        }
        assertTrue(out.toString().contains("TESTS PASSED!"));
    }

    @Test
    void legacyEncoderIsDeterministicForASalt() throws Exception {
        final PBKDF2PasswordEncoder encoder = new PBKDF2PasswordEncoder();
        final byte[] salt = "salt1234".getBytes(StandardCharsets.UTF_8);
        final byte[] first = encoder.encode("password", salt);
        assertEquals(20, first.length);
        assertArrayEquals(first, encoder.encode("password", salt));
        assertTrue(encoder.authenticate("password", first, salt));
        assertFalse(encoder.authenticate("Password", first, salt));
        assertFalse(encoder.authenticate("password", first, "other123".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void legacyEncoderGeneratesSalts() throws Exception {
        final PBKDF2PasswordEncoder encoder = new PBKDF2PasswordEncoder();
        final byte[] a = encoder.generateSalt();
        assertEquals(8, a.length);
        assertFalse(java.util.Arrays.equals(a, encoder.generateSalt()));
    }

    @Test
    void legacyMainPrints() throws Exception {
        final PrintStream saved = System.out;
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        try {
            PBKDF2PasswordEncoder.main(new String[0]);
        } finally {
            System.setOut(saved);
        }
        assertTrue(out.toString().startsWith("salt="));
    }
}
