package com.thiranex.auth.filter;

import com.thiranex.auth.util.CsrfUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class SecurityFiltersTest {

    @Test
    void authFilterShouldRedirectUnauthenticatedUserToLogin() throws Exception {
        AuthFilter filter = new AuthFilter();
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse res = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        when(req.getSession(false)).thenReturn(null);
        when(req.getContextPath()).thenReturn("/secure-login-system");

        filter.doFilter(req, res, chain);

        verify(res).sendRedirect("/secure-login-system/login");
        verifyNoInteractions(chain);
    }

    @Test
    void csrfFilterShouldRejectPostWithoutValidToken() throws Exception {
        CsrfFilter filter = new CsrfFilter();
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse res = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);
        HttpSession session = mock(HttpSession.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);

        when(req.getRequestURI()).thenReturn("/secure-login-system/login");
        when(req.getMethod()).thenReturn("POST");
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute(CsrfUtil.SESSION_ATTR)).thenReturn("expected-token");
        when(req.getParameter(CsrfUtil.FORM_PARAM)).thenReturn("wrong-token");
        when(req.getRequestDispatcher("/WEB-INF/views/error.jsp")).thenReturn(dispatcher);

        filter.doFilter(req, res, chain);

        verify(res).setStatus(HttpServletResponse.SC_FORBIDDEN);
        verify(dispatcher).forward(req, res);
        verifyNoInteractions(chain);
    }

    @Test
    void securityHeadersFilterShouldSetDefensiveHeaders() throws Exception {
        SecurityHeadersFilter filter = new SecurityHeadersFilter();
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse res = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        when(req.getRequestURI()).thenReturn("/secure-login-system/login");

        filter.doFilter(req, res, chain);

        verify(res).setHeader("X-Content-Type-Options", "nosniff");
        verify(res).setHeader("X-Frame-Options", "DENY");
        verify(res).setHeader(eq("Content-Security-Policy"), anyString());
        verify(chain).doFilter(req, res);
    }
}
