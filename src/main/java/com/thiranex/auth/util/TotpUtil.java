package com.thiranex.auth.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Locale;

/**
 * RFC 6238 Time-Based One-Time Password (TOTP) implementation for 2FA.
 */
public final class TotpUtil {

    private static final String BASE32_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
    private static final int TIME_STEP_SECONDS = 30;
    private static final int CODE_DIGITS = 6;
    private static final int ALLOWED_DRIFT_STEPS = 1;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private TotpUtil() {
    }

    /**
     * Generates a 160-bit Base32-encoded TOTP secret.
     */
    public static String generateSecret() {
        byte[] bytes = new byte[20];
        SECURE_RANDOM.nextBytes(bytes);
        return encodeBase32(bytes);
    }

    /**
     * Builds a standard otpauth:// URI compatible with Google Authenticator, Authy, etc.
     */
    public static String buildOtpAuthUri(String issuer, String accountName, String secret) {
        String encIssuer = URLEncoder.encode(issuer, StandardCharsets.UTF_8).replace("+", "%20");
        String encAccount = URLEncoder.encode(accountName, StandardCharsets.UTF_8).replace("+", "%20");
        return "otpauth://totp/" + encIssuer + ":" + encAccount
                + "?secret=" + secret
                + "&issuer=" + encIssuer
                + "&algorithm=SHA1&digits=" + CODE_DIGITS
                + "&period=" + TIME_STEP_SECONDS;
    }

    /**
     * Verifies a 6-digit TOTP code against the secret for the current time step (+/- 1 step).
     */
    public static boolean verifyCode(String base32Secret, String code) {
        return verifyCodeAt(base32Secret, code, Instant.now().getEpochSecond());
    }

    public static boolean verifyCodeAt(String base32Secret, String code, long epochSeconds) {
        if (base32Secret == null || base32Secret.isBlank() || !ValidationUtil.isValidTotpCode(code)) {
            return false;
        }
        byte[] key = decodeBase32(base32Secret);
        long currentStep = epochSeconds / TIME_STEP_SECONDS;
        byte[] submittedBytes = code.trim().getBytes(StandardCharsets.UTF_8);

        for (int offset = -ALLOWED_DRIFT_STEPS; offset <= ALLOWED_DRIFT_STEPS; offset++) {
            String expected = generateCodeForStep(key, currentStep + offset);
            if (MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), submittedBytes)) {
                return true;
            }
        }
        return false;
    }

    public static String generateCodeForStep(byte[] key, long timeStep) {
        try {
            byte[] data = ByteBuffer.allocate(8).putLong(timeStep).array();
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(key, "HmacSHA1"));
            byte[] hash = mac.doFinal(data);

            int offset = hash[hash.length - 1] & 0x0F;
            int binary = ((hash[offset] & 0x7F) << 24)
                    | ((hash[offset + 1] & 0xFF) << 16)
                    | ((hash[offset + 2] & 0xFF) << 8)
                    | (hash[offset + 3] & 0xFF);
            int otp = binary % 1_000_000;
            return String.format(Locale.ROOT, "%06d", otp);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Failed to compute TOTP code", e);
        }
    }

    public static String encodeBase32(byte[] data) {
        StringBuilder out = new StringBuilder((data.length * 8 + 4) / 5);
        int buffer = 0;
        int bitsLeft = 0;
        for (byte b : data) {
            buffer = (buffer << 8) | (b & 0xFF);
            bitsLeft += 8;
            while (bitsLeft >= 5) {
                int index = (buffer >> (bitsLeft - 5)) & 0x1F;
                bitsLeft -= 5;
                out.append(BASE32_ALPHABET.charAt(index));
            }
        }
        if (bitsLeft > 0) {
            int index = (buffer << (5 - bitsLeft)) & 0x1F;
            out.append(BASE32_ALPHABET.charAt(index));
        }
        return out.toString();
    }

    public static byte[] decodeBase32(String base32) {
        String clean = base32.trim().replace("=", "").replace(" ", "").toUpperCase(Locale.ROOT);
        byte[] out = new byte[(clean.length() * 5) / 8];
        int buffer = 0;
        int bitsLeft = 0;
        int count = 0;
        for (int i = 0; i < clean.length(); i++) {
            int val = BASE32_ALPHABET.indexOf(clean.charAt(i));
            if (val < 0) {
                throw new IllegalArgumentException("Invalid Base32 character");
            }
            buffer = (buffer << 5) | val;
            bitsLeft += 5;
            if (bitsLeft >= 8) {
                out[count++] = (byte) ((buffer >> (bitsLeft - 8)) & 0xFF);
                bitsLeft -= 8;
            }
        }
        return out;
    }
}
