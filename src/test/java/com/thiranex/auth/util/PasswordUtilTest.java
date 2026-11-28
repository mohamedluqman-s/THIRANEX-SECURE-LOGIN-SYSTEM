package com.thiranex.auth.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void hashAndVerifyShouldWorkWithoutStoringPlaintext() {
        String raw = "Secure@2026!";
        String hash1 = PasswordUtil.hashPassword(raw);
        String hash2 = PasswordUtil.hashPassword(raw);

        assertNotEquals(raw, hash1);
        assertNotEquals(hash1, hash2); // unique random salt per hash
        assertTrue(hash1.startsWith("$2a$12$"));
        assertTrue(PasswordUtil.verifyPassword(raw, hash1));
        assertFalse(PasswordUtil.verifyPassword("Wrong@2026!", hash1));
        assertFalse(PasswordUtil.verifyPassword(raw, null));
    }

    @Test
    void validateStrengthShouldEnforcePolicy() {
        assertNull(PasswordUtil.validateStrength("ValidPass#1"));
        assertNotNull(PasswordUtil.validateStrength("short1!"));
        assertNotNull(PasswordUtil.validateStrength("nouppercase1!"));
        assertNotNull(PasswordUtil.validateStrength("NOLOWERCASE1!"));
        assertNotNull(PasswordUtil.validateStrength("NoDigitsHere!"));
        assertNotNull(PasswordUtil.validateStrength("NoSpecial123"));
        assertNotNull(PasswordUtil.validateStrength("Has Space1!a"));
    }
}
