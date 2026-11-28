package com.thiranex.auth.filter;

import com.thiranex.auth.dao.RememberTokenDAO;
import com.thiranex.auth.dao.UserDAO;
import com.thiranex.auth.model.User;
import com.thiranex.auth.util.CsrfUtil;
import com.thiranex.auth.util.RememberMeHelper;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Protects authenticated routes from unauthenticated access.
 * Supports secure Remember-Me token auto-login with validator rotation.
 */
@WebFilter(urlPatterns = {"/dashboard", "/change-password", "/security-2fa", "/logout"})
public class AuthFilter implements Filter {

    private final UserDAO userDAO = new UserDAO();
    private final RememberTokenDAO rememberTokenDAO = new RememberTokenDAO();

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        HttpSession session = request.getSession(false);
        User authenticatedUser = (session != null) ? (User) session.getAttribute("authenticatedUser") : null;

        if (authenticatedUser == null) {
            try {
                Optional<Long> rememberedUserId = RememberMeHelper.validateAndRotateCookie(
                        request, response, rememberTokenDAO);
                if (rememberedUserId.isPresent()) {
                    Optional<User> optUser = userDAO.findById(rememberedUserId.get());
                    if (optUser.isPresent() && optUser.get().isActive()) {
                        authenticatedUser = optUser.get();
                        HttpSession newSession = request.getSession(true);
                        request.changeSessionId();
                        newSession.setAttribute("authenticatedUser", authenticatedUser);
                        CsrfUtil.rotateToken(newSession);
                    }
                }
            } catch (SQLException ignored) {
                // Fall through to login redirect
            }
        }

        if (authenticatedUser == null) {
            String contextPath = request.getContextPath();
            String query = (request.getRequestedSessionId() != null && !request.isRequestedSessionIdValid())
                    ? "?expired=true" : "";
            response.sendRedirect(contextPath + "/login" + query);
            return;
        }

        chain.doFilter(req, res);
    }
}
