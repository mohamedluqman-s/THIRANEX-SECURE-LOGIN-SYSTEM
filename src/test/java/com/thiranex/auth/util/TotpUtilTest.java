package com.thiranex.auth.util;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class TotpUtilTest {

    @Test
    void generatedSecretAndCodeShouldVerifyWithinWindow() {
        String secret = TotpUtil.generateSecret();
        assertNotNull(secret);
        assertEquals(32, secret.length());

        long now = 1_700_000_000L;
        byte[] key = TotpUtil.decodeBase32(secret);
        String code = TotpUtil.generateCodeForStep(key, now / 30L);

        assertEquals(6, code.length());
        assertTrue(TotpUtil.verifyCodeAt(secret, code, now));
        assertTrue(TotpUtil.verifyCodeAt(secret, code, now + 30L)); // +1 step drift
        assertTrue(TotpUtil.verifyCodeAt(secret, code, now - 30L)); // -1 step drift
        assertFalse(TotpUtil.verifyCodeAt(secret, "000000", now + 3600L));
    }

    @Test
    void rfc6238TestVectorSha1ShouldMatchStandard() {
        // RFC 6238 Appendix B SHA-1 secret: "12345678901234567890"
        byte[] rfcKey = "12345678901234567890".getBytes(StandardCharsets.US_ASCII);
        String base32 = TotpUtil.encodeBase32(rfcKey);
        assertEquals("GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ", base32);
        assertArrayEquals(rfcKey, TotpUtil.decodeBase32(base32));

        // At t = 59s (step 1), RFC 6238 SHA-1 8-digit TOTP is 94287082 -> 6-digit is 287082
        assertTrue(TotpUtil.verifyCodeAt(base32, "287082", 59L));
        // At t = 1111111109s (step 37037036), RFC 6238 SHA-1 8-digit TOTP is 07081804 -> 6-digit is 081804
        assertTrue(TotpUtil.verifyCodeAt(base32, "081804", 1_111_111_109L));
    }

    @Test
    void otpAuthUriAndQrCodeShouldBeValid() {
        String uri = TotpUtil.buildOtpAuthUri("Thiranex SecureAuth", "user@example.com", "JBSWY3DPEHPK3PXP");
        assertTrue(uri.startsWith("otpauth://totp/"));
        assertTrue(uri.contains("secret=JBSWY3DPEHPK3PXP"));
        assertTrue(uri.contains("digits=6"));
        assertTrue(uri.contains("period=30"));

        String dataUri = QrCodeUtil.generatePngDataUri(uri, 200, 200);
        assertTrue(dataUri.startsWith("data:image/png;base64,"));
        assertTrue(dataUri.length() > 200);
    }
}
