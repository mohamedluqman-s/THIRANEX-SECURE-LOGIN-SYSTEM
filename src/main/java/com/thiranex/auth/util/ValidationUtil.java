package com.thiranex.auth.util;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Server-side input validation and sanitization helpers.
 */
public final class ValidationUtil {

    private static final Pattern FULL_NAME_PATTERN =
            Pattern.compile("^[\\p{L} .'-]{2,100}$");
    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[a-zA-Z0-9][a-zA-Z0-9._-]{2,49}$");
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private ValidationUtil() {
    }

    public static String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    public static String normalizeEmail(String email) {
        return trimOrEmpty(email).toLowerCase(Locale.ROOT);
    }

    public static String normalizeUsername(String username) {
        return trimOrEmpty(username).toLowerCase(Locale.ROOT);
    }

    public static boolean isValidFullName(String fullName) {
        String trimmed = trimOrEmpty(fullName);
        return FULL_NAME_PATTERN.matcher(trimmed).matches();
    }

    public static boolean isValidUsername(String username) {
        String trimmed = trimOrEmpty(username);
        return USERNAME_PATTERN.matcher(trimmed).matches();
    }

    public static boolean isValidEmail(String email) {
        String trimmed = trimOrEmpty(email);
        return trimmed.length() <= 150 && EMAIL_PATTERN.matcher(trimmed).matches();
    }

    public static boolean isValidTotpCode(String code) {
        if (code == null) {
            return false;
        }
        String trimmed = code.trim();
        if (trimmed.length() != 6) {
            return false;
        }
        for (int i = 0; i < trimmed.length(); i++) {
            if (!Character.isDigit(trimmed.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static String extractClientIp(HttpServletRequest request) {
        String ip = request.getRemoteAddr();
        if (ip == null || ip.isBlank()) {
            return "unknown";
        }
        return ip.length() > 45 ? ip.substring(0, 45) : ip;
    }
}
