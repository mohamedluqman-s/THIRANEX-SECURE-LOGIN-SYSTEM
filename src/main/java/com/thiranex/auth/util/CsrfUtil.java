package com.thiranex.auth.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Synchronizer Token Pattern helper for Cross-Site Request Forgery (CSRF) protection.
 */
public final class CsrfUtil {

    public static final String SESSION_ATTR = "csrfToken";
    public static final String FORM_PARAM = "csrfToken";

    private CsrfUtil() {
    }

    public static String getOrCreateToken(HttpSession session) {
        Object existing = session.getAttribute(SESSION_ATTR);
        if (existing instanceof String token && !token.isEmpty()) {
            return token;
        }
        String token = TokenUtil.generateSecureToken(32);
        session.setAttribute(SESSION_ATTR, token);
        return token;
    }

    public static void rotateToken(HttpSession session) {
        session.setAttribute(SESSION_ATTR, TokenUtil.generateSecureToken(32));
    }

    public static boolean isValid(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        Object sessionObj = session.getAttribute(SESSION_ATTR);
        String submitted = request.getParameter(FORM_PARAM);
        if (submitted == null) {
            submitted = request.getHeader("X-CSRF-Token");
        }
        if (!(sessionObj instanceof String expected) || submitted == null || submitted.isEmpty()) {
            return false;
        }
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                submitted.getBytes(StandardCharsets.UTF_8)
        );
    }
}
