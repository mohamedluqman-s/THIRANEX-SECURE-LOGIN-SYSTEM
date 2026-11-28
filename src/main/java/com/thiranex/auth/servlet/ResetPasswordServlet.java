package com.thiranex.auth.servlet;

import com.thiranex.auth.dao.PasswordResetDAO;
import com.thiranex.auth.dao.RememberTokenDAO;
import com.thiranex.auth.dao.UserDAO;
import com.thiranex.auth.model.PasswordResetToken;
import com.thiranex.auth.util.PasswordUtil;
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
 * Validates a single-use password reset token and updates the user's password with BCrypt.
 */
@WebServlet("/reset-password")
public class ResetPasswordServlet extends HttpServlet {

    private final PasswordResetDAO passwordResetDAO = new PasswordResetDAO();
    private final UserDAO userDAO = new UserDAO();
    private final RememberTokenDAO rememberTokenDAO = new RememberTokenDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String rawToken = ValidationUtil.trimOrEmpty(request.getParameter("token"));
        if (rawToken.isEmpty()) {
            request.setAttribute("tokenInvalid", true);
            request.setAttribute("error", "Password reset link is missing or invalid.");
            request.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(request, response);
            return;
        }

        try {
            String tokenHash = TokenUtil.sha256Hex(rawToken);
            Optional<PasswordResetToken> optToken = passwordResetDAO.findValidTokenByHash(tokenHash);
            if (optToken.isEmpty()) {
                request.setAttribute("tokenInvalid", true);
                request.setAttribute("error", "This password reset link is invalid or has expired.");
            } else {
                request.setAttribute("token", rawToken);
            }
        } catch (SQLException e) {
            getServletContext().log("Database error validating reset token", e);
            request.setAttribute("tokenInvalid", true);
            request.setAttribute("error", "Unable to validate reset link right now.");
        }

        request.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String rawToken = ValidationUtil.trimOrEmpty(request.getParameter("token"));
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        request.setAttribute("token", rawToken);

        if (rawToken.isEmpty()) {
            request.setAttribute("tokenInvalid", true);
            request.setAttribute("error", "Invalid password reset request.");
            request.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(request, response);
            return;
        }

        String strengthError = PasswordUtil.validateStrength(newPassword);
        if (strengthError != null) {
            request.setAttribute("error", strengthError);
            request.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(request, response);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("error", "Passwords do not match.");
            request.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(request, response);
            return;
        }

        try {
            String tokenHash = TokenUtil.sha256Hex(rawToken);
            Optional<PasswordResetToken> optToken = passwordResetDAO.findValidTokenByHash(tokenHash);
            if (optToken.isEmpty()) {
                request.setAttribute("tokenInvalid", true);
                request.setAttribute("error", "This password reset link is invalid or has expired.");
                request.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(request, response);
                return;
            }

            PasswordResetToken resetToken = optToken.get();
            userDAO.updatePassword(resetToken.getUserId(), PasswordUtil.hashPassword(newPassword));
            passwordResetDAO.markTokenUsed(resetToken.getId());
            rememberTokenDAO.deleteAllForUser(resetToken.getUserId());

            response.sendRedirect(request.getContextPath() + "/login?reset=true");
        } catch (SQLException e) {
            getServletContext().log("Database error resetting password", e);
            request.setAttribute("error", "Unable to reset password right now. Please try again.");
            request.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(request, response);
        }
    }
}
