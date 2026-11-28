package com.thiranex.auth.servlet;

import com.thiranex.auth.dao.RememberTokenDAO;
import com.thiranex.auth.dao.UserDAO;
import com.thiranex.auth.model.User;
import com.thiranex.auth.util.CsrfUtil;
import com.thiranex.auth.util.PasswordUtil;
import com.thiranex.auth.util.RememberMeHelper;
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
 * Allows authenticated users to change their password after verifying their current password.
 */
@WebServlet("/change-password")
public class ChangePasswordServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final RememberTokenDAO rememberTokenDAO = new RememberTokenDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/change-password.jsp").forward(request, response);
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

        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (currentPassword == null || currentPassword.isEmpty()) {
            request.setAttribute("error", "Please enter your current password.");
            request.getRequestDispatcher("/WEB-INF/views/change-password.jsp").forward(request, response);
            return;
        }

        String strengthError = PasswordUtil.validateStrength(newPassword);
        if (strengthError != null) {
            request.setAttribute("error", strengthError);
            request.getRequestDispatcher("/WEB-INF/views/change-password.jsp").forward(request, response);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("error", "New passwords do not match.");
            request.getRequestDispatcher("/WEB-INF/views/change-password.jsp").forward(request, response);
            return;
        }

        if (currentPassword.equals(newPassword)) {
            request.setAttribute("error", "New password must be different from your current password.");
            request.getRequestDispatcher("/WEB-INF/views/change-password.jsp").forward(request, response);
            return;
        }

        try {
            Optional<User> optUser = userDAO.findById(sessionUser.getId());
            if (optUser.isEmpty()) {
                session.invalidate();
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }

            User user = optUser.get();
            if (!PasswordUtil.verifyPassword(currentPassword, user.getPasswordHash())) {
                request.setAttribute("error", "Current password is incorrect.");
                request.getRequestDispatcher("/WEB-INF/views/change-password.jsp").forward(request, response);
                return;
            }

            String newHash = PasswordUtil.hashPassword(newPassword);
            userDAO.updatePassword(user.getId(), newHash);

            // Invalidate all persistent Remember-Me sessions and rotate active session ID
            rememberTokenDAO.deleteAllForUser(user.getId());
            RememberMeHelper.clearCookie(request, response);
            request.changeSessionId();
            CsrfUtil.rotateToken(session);

            user.setPasswordHash(newHash);
            session.setAttribute("authenticatedUser", user);
            request.setAttribute("success", "Your password has been updated securely.");
            request.getRequestDispatcher("/WEB-INF/views/change-password.jsp").forward(request, response);
        } catch (SQLException e) {
            getServletContext().log("Database error during password change", e);
            request.setAttribute("error", "Unable to update password right now. Please try again.");
            request.getRequestDispatcher("/WEB-INF/views/change-password.jsp").forward(request, response);
        }
    }
}
