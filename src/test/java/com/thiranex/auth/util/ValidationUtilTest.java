package com.thiranex.auth.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilTest {

    @Test
    void emailValidationShouldAcceptValidAndRejectMalformed() {
        assertTrue(ValidationUtil.isValidEmail("intern@thiranex.com"));
        assertFalse(ValidationUtil.isValidEmail("not-an-email"));
        assertFalse(ValidationUtil.isValidEmail("admin' OR '1'='1"));
    }

    @Test
    void usernameValidationShouldRejectSqlInjectionAndInvalidChars() {
        assertTrue(ValidationUtil.isValidUsername("alice_2026"));
        assertTrue(ValidationUtil.isValidUsername("john.doe-1"));
        assertFalse(ValidationUtil.isValidUsername("ab"));
        assertFalse(ValidationUtil.isValidUsername("admin' --"));
        assertFalse(ValidationUtil.isValidUsername("_leadingunderscore"));
    }

    @Test
    void fullNameAndTotpValidation() {
        assertTrue(ValidationUtil.isValidFullName("Mohammed Ali"));
        assertTrue(ValidationUtil.isValidFullName("O'Connor-Smith"));
        assertFalse(ValidationUtil.isValidFullName("A"));
        assertFalse(ValidationUtil.isValidFullName("<script>alert(1)</script>"));

        assertTrue(ValidationUtil.isValidTotpCode("123456"));
        assertFalse(ValidationUtil.isValidTotpCode("12345"));
        assertFalse(ValidationUtil.isValidTotpCode("12ab56"));
    }
}
