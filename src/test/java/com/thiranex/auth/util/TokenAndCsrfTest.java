package com.thiranex.auth.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TokenAndCsrfTest {

    @Test
    void tokenAndSha256ShouldBeCryptographicallySound() {
        String t1 = TokenUtil.generateSecureToken(32);
        String t2 = TokenUtil.generateSecureToken(32);
        assertNotEquals(t1, t2);

        String h1 = TokenUtil.sha256Hex(t1);
        assertEquals(64, h1.length());
        assertEquals(h1, TokenUtil.sha256Hex(t1));
        assertNotEquals(h1, TokenUtil.sha256Hex(t2));
    }

    @Test
    void csrfValidationShouldAcceptMatchingTokenAndRejectMismatch() {
        HttpSession session = mock(HttpSession.class);
        when(session.getAttribute(CsrfUtil.SESSION_ATTR)).thenReturn("valid-csrf-token");

        HttpServletRequest validReq = mock(HttpServletRequest.class);
        when(validReq.getSession(false)).thenReturn(session);
        when(validReq.getParameter(CsrfUtil.FORM_PARAM)).thenReturn("valid-csrf-token");
        assertTrue(CsrfUtil.isValid(validReq));

        HttpServletRequest invalidReq = mock(HttpServletRequest.class);
        when(invalidReq.getSession(false)).thenReturn(session);
        when(invalidReq.getParameter(CsrfUtil.FORM_PARAM)).thenReturn("forged-token");
        assertFalse(CsrfUtil.isValid(invalidReq));
    }
}
