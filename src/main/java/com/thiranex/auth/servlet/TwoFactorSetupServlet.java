package com.thiranex.auth.servlet;

import com.thiranex.auth.dao.UserDAO;
import com.thiranex.auth.model.User;
import com.thiranex.auth.util.PasswordUtil;
import com.thiranex.auth.util.QrCodeUtil;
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
 * Manages TOTP Two-Factor Authentication setup and disabling for authenticated users.
 */
@WebServlet("/security-2fa")
public class TwoFactorSetupServlet extends HttpServlet {

    private static final String PENDING_SECRET_ATTR = "pendingTotpSecret";
    private static final String ISSUER_NAME = "Thiranex SecureAuth";

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("authenticatedUser") : null;
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (!user.isTotpEnabled()) {
            populateSetupAttributes(request, session, user);
        }

        request.setAttribute("user", user);
        request.getRequestDispatcher("/WEB-INF/views/security-2fa.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User sessionUser = (session != null) ? (User) session.getAttribute("authenticatedUser") : null;
        if (sessionUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = ValidationUtil.trimOrEmpty(request.getParameter("action"));

        try {
            Optional<User> optUser = userDAO.findById(sessionUser.getId());
            if (optUser.isEmpty()) {
                session.invalidate();
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            User user = optUser.get();

            if ("enable".equals(action)) {
                String secret = (String) session.getAttribute(PENDING_SECRET_ATTR);
                String code = ValidationUtil.trimOrEmpty(request.getParameter("code"));

                if (secret == null || secret.isBlank()) {
                    secret = TotpUtil.generateSecret();
                    session.setAttribute(PENDING_SECRET_ATTR, secret);
                }

                if (!TotpUtil.verifyCode(secret, code)) {
                    request.setAttribute("error", "Invalid 6-digit authenticator code. Please check your app and try again.");
                    populateSetupAttributes(request, session, user);
                    request.setAttribute("user", user);
                    request.getRequestDispatcher("/WEB-INF/views/security-2fa.jsp").forward(request, response);
                    return;
                }

                userDAO.enableTotp(user.getId(), secret);
                session.removeAttribute(PENDING_SECRET_ATTR);
                user.setTotpEnabled(true);
                user.setTotpSecret(secret);
                session.setAttribute("authenticatedUser", user);
                request.setAttribute("success", "Two-Factor Authentication (TOTP) is now enabled on your account.");
            } else if ("disable".equals(action)) {
                String currentPassword = request.getParameter("currentPassword");
                if (!PasswordUtil.verifyPassword(currentPassword, user.getPasswordHash())) {
                    request.setAttribute("error", "Incorrect password. Password verification is required to disable 2FA.");
                    request.setAttribute("user", user);
                    request.getRequestDispatcher("/WEB-INF/views/security-2fa.jsp").forward(request, response);
                    return;
                }

                userDAO.disableTotp(user.getId());
                user.setTotpEnabled(false);
                user.setTotpSecret(null);
                session.setAttribute("authenticatedUser", user);
                session.removeAttribute(PENDING_SECRET_ATTR);
                populateSetupAttributes(request, session, user);
                request.setAttribute("success", "Two-Factor Authentication has been disabled.");
            }

            request.setAttribute("user", user);
            request.getRequestDispatcher("/WEB-INF/views/security-2fa.jsp").forward(request, response);
        } catch (SQLException e) {
            getServletContext().log("Database error updating 2FA settings", e);
            request.setAttribute("error", "Unable to update 2FA settings right now. Please try again.");
            request.setAttribute("user", sessionUser);
            request.getRequestDispatcher("/WEB-INF/views/security-2fa.jsp").forward(request, response);
        }
    }

    private void populateSetupAttributes(HttpServletRequest request, HttpSession session, User user) {
        String secret = (String) session.getAttribute(PENDING_SECRET_ATTR);
        if (secret == null || secret.isBlank()) {
            secret = TotpUtil.generateSecret();
            session.setAttribute(PENDING_SECRET_ATTR, secret);
        }
        String otpAuthUri = TotpUtil.buildOtpAuthUri(ISSUER_NAME, user.getEmail(), secret);
        request.setAttribute("totpSecret", secret);
        request.setAttribute("otpAuthUri", otpAuthUri);
        request.setAttribute("qrCodeDataUri", QrCodeUtil.generatePngDataUri(otpAuthUri, 200, 200));
    }
}
