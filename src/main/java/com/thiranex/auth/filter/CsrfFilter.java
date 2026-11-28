package com.thiranex.auth.filter;

import com.thiranex.auth.util.CsrfUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Validates CSRF tokens on all state-changing POST requests and ensures a CSRF token
 * exists on GET requests for forms.
 */
@WebFilter("/*")
public class CsrfFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String uri = request.getRequestURI();
        if (uri.contains("/assets/")) {
            chain.doFilter(req, res);
            return;
        }

        if ("POST".equalsIgnoreCase(request.getMethod())) {
            if (!CsrfUtil.isValid(request)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                request.setAttribute("errorTitle", "Security Verification Failed");
                request.setAttribute("errorMessage",
                        "Your form session expired or failed CSRF validation. Please refresh and try again.");
                request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
                return;
            }
        } else {
            CsrfUtil.getOrCreateToken(request.getSession(true));
        }

        chain.doFilter(req, res);
    }
}
