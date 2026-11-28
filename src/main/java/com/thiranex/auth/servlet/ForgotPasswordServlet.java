package com.thiranex.auth.servlet;

import com.thiranex.auth.dao.PasswordResetDAO;
import com.thiranex.auth.dao.UserDAO;
import com.thiranex.auth.model.User;
import com.thiranex.auth.util.DBConnection;
import com.thiranex.auth.util.TokenUtil;
import com.thiranex.auth.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Handles password recovery requests without revealing whether an email address is registered.
 */
@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final PasswordResetDAO passwordResetDAO = new PasswordResetDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = ValidationUtil.normalizeEmail(request.getParameter("email"));

        if (!ValidationUtil.isValidEmail(email)) {
            request.setAttribute("error", "Please enter a valid email address.");
            request.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(request, response);
            return;
        }

        // Always show a generic confirmation message to prevent account enumeration
        String genericMessage = "If an account matching that email address exists, "
                + "a password reset link has been generated (valid for "
                + PasswordResetDAO.TOKEN_EXPIRY_MINUTES + " minutes).";

        try {
            Optional<User> optUser = userDAO.findByEmail(email);
            if (optUser.isPresent() && optUser.get().isActive()) {
                String rawToken = TokenUtil.generateSecureToken(32);
                String tokenHash = TokenUtil.sha256Hex(rawToken);
                passwordResetDAO.createToken(optUser.get().getId(), tokenHash);

                String resetUrl = request.getScheme() + "://" + request.getServerName()
                        + ":" + request.getServerPort()
                        + request.getContextPath() + "/reset-password?token=" + rawToken;

                if (DBConnection.isDevMode()) {
                    getServletContext().log("[DEV-ONLY] Password reset link for " + email + ": " + resetUrl);
                    request.setAttribute("devResetLink", resetUrl);
                }
            }
            request.setAttribute("success", genericMessage);
            request.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(request, response);
        } catch (SQLException e) {
            getServletContext().log("Database error during forgot-password", e);
            request.setAttribute("error", "Unable to process your request right now. Please try again later.");
            request.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(request, response);
        }
    }
}
