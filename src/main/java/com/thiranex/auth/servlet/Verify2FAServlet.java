package com.thiranex.auth.servlet;

import com.thiranex.auth.dao.RememberTokenDAO;
import com.thiranex.auth.dao.UserDAO;
import com.thiranex.auth.model.User;
import com.thiranex.auth.util.CsrfUtil;
import com.thiranex.auth.util.RememberMeHelper;
import com.thiranex.auth.util.TotpUtil;
import com.thiranex.auth.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Verifies the 6-digit TOTP 2FA code during login for accounts with 2FA enabled.
 */
@WebServlet("/verify-2fa")
public class Verify2FAServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final RememberTokenDAO rememberTokenDAO = new RememberTokenDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("pending2faUserId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        request.getRequestDispatcher("/WEB-INF/views/verify-2fa.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("pending2faUserId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        long userId = (Long) session.getAttribute("pending2faUserId");
        boolean rememberMe = Boolean.TRUE.equals(session.getAttribute("pending2faRememberMe"));
        String code = ValidationUtil.trimOrEmpty(request.getParameter("code"));

        if (!ValidationUtil.isValidTotpCode(code)) {
            request.setAttribute("error", "Please enter a valid 6-digit verification code.");
            request.getRequestDispatcher("/WEB-INF/views/verify-2fa.jsp").forward(request, response);
            return;
        }

        try {
            Optional<User> optUser = userDAO.findById(userId);
            if (optUser.isEmpty() || !optUser.get().isTotpEnabled()) {
                session.invalidate();
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }

            User user = optUser.get();
            if (!TotpUtil.verifyCode(user.getTotpSecret(), code)) {
                request.setAttribute("error", "Invalid or expired 2FA code. Please try again.");
                request.getRequestDispatcher("/WEB-INF/views/verify-2fa.jsp").forward(request, response);
                return;
            }

            session.removeAttribute("pending2faUserId");
            session.removeAttribute("pending2faRememberMe");
            request.changeSessionId();
            CsrfUtil.rotateToken(session);

            userDAO.updateLastLogin(user.getId());
            User refreshed = userDAO.findById(user.getId()).orElse(user);
            session.setAttribute("authenticatedUser", refreshed);
            if (rememberMe) {
                RememberMeHelper.issueCookie(request, response, refreshed.getId(), rememberTokenDAO);
            }
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } catch (SQLException e) {
            getServletContext().log("Database error during 2FA verification", e);
            request.setAttribute("error", "Unable to verify 2FA right now. Please try again.");
            request.getRequestDispatcher("/WEB-INF/views/verify-2fa.jsp").forward(request, response);
        }
    }
}
