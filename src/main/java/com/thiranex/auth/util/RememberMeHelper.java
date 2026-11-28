package com.thiranex.auth.util;

import com.thiranex.auth.dao.RememberTokenDAO;
import com.thiranex.auth.model.RememberToken;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Helper for managing secure Remember-Me cookies (selector:validator pattern).
 */
public final class RememberMeHelper {

    public static final String COOKIE_NAME = "SLS_REMEMBER";
    private static final int COOKIE_MAX_AGE_SECONDS = RememberTokenDAO.REMEMBER_DAYS * 24 * 60 * 60;

    private RememberMeHelper() {
    }

    public static void issueCookie(HttpServletRequest request, HttpServletResponse response, long userId,
                                   RememberTokenDAO rememberTokenDAO) throws SQLException {
        String selector = TokenUtil.generateSecureToken(18); // 24 chars Base64URL
        String validator = TokenUtil.generateSecureToken(32);
        String validatorHash = TokenUtil.sha256Hex(validator);

        rememberTokenDAO.createToken(userId, selector, validatorHash);
        setCookie(request, response, selector + ":" + validator, COOKIE_MAX_AGE_SECONDS);
    }

    public static Optional<Long> validateAndRotateCookie(HttpServletRequest request, HttpServletResponse response,
                                                         RememberTokenDAO rememberTokenDAO) throws SQLException {
        String raw = getCookieValue(request);
        if (raw == null) {
            return Optional.empty();
        }
        String[] parts = raw.split(":", 2);
        if (parts.length != 2 || parts[0].length() != 24 || parts[1].isEmpty()) {
            clearCookie(request, response);
            return Optional.empty();
        }

        String selector = parts[0];
        String validator = parts[1];
        Optional<RememberToken> optToken = rememberTokenDAO.findValidBySelector(selector);
        if (optToken.isEmpty()) {
            clearCookie(request, response);
            return Optional.empty();
        }

        RememberToken token = optToken.get();
        String expectedHash = token.getValidatorHash();
        String actualHash = TokenUtil.sha256Hex(validator);

        if (!MessageDigest.isEqual(
                expectedHash.getBytes(StandardCharsets.UTF_8),
                actualHash.getBytes(StandardCharsets.UTF_8))) {
            // Possible token theft: revoke all remember-me tokens for this user
            rememberTokenDAO.deleteAllForUser(token.getUserId());
            clearCookie(request, response);
            return Optional.empty();
        }

        // Rotate validator on every successful use
        String newValidator = TokenUtil.generateSecureToken(32);
        rememberTokenDAO.rotateValidator(token.getId(), TokenUtil.sha256Hex(newValidator));
        setCookie(request, response, selector + ":" + newValidator, COOKIE_MAX_AGE_SECONDS);
        return Optional.of(token.getUserId());
    }

    public static void revokeCurrentCookie(HttpServletRequest request, HttpServletResponse response,
                                           RememberTokenDAO rememberTokenDAO) {
        String raw = getCookieValue(request);
        if (raw != null) {
            String[] parts = raw.split(":", 2);
            if (parts.length == 2 && parts[0].length() == 24) {
                try {
                    rememberTokenDAO.deleteBySelector(parts[0]);
                } catch (SQLException ignored) {
                }
            }
        }
        clearCookie(request, response);
    }

    public static void clearCookie(HttpServletRequest request, HttpServletResponse response) {
        setCookie(request, response, "", 0);
    }

    private static String getCookieValue(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie c : cookies) {
            if (COOKIE_NAME.equals(c.getName())) {
                return c.getValue();
            }
        }
        return null;
    }

    private static void setCookie(HttpServletRequest request, HttpServletResponse response,
                                  String value, int maxAgeSeconds) {
        String contextPath = request.getContextPath();
        String path = (contextPath == null || contextPath.isEmpty()) ? "/" : contextPath;
        StringBuilder header = new StringBuilder();
        header.append(COOKIE_NAME).append("=").append(value)
                .append("; Path=").append(path)
                .append("; Max-Age=").append(maxAgeSeconds)
                .append("; HttpOnly; SameSite=Lax");
        if (request.isSecure()) {
            header.append("; Secure");
        }
        response.addHeader("Set-Cookie", header.toString());
    }
}
