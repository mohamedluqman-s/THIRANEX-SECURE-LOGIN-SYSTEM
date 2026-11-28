package com.thiranex.auth.servlet;

import com.thiranex.auth.dao.UserDAO;
import com.thiranex.auth.model.User;
import com.thiranex.auth.util.PasswordUtil;
import com.thiranex.auth.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

/**
 * Handles new user registration with server-side validation and BCrypt password hashing.
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("authenticatedUser") != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String fullName = ValidationUtil.trimOrEmpty(request.getParameter("fullName"));
        String email = ValidationUtil.normalizeEmail(request.getParameter("email"));
        String username = ValidationUtil.normalizeUsername(request.getParameter("username"));
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        request.setAttribute("fullName", fullName);
        request.setAttribute("email", email);
        request.setAttribute("username", username);

        String error = validateRegistrationInput(fullName, email, username, password, confirmPassword);
        if (error != null) {
            request.setAttribute("error", error);
            request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
            return;
        }

        try {
            if (userDAO.existsByEmail(email)) {
                request.setAttribute("error", "An account with this email address already exists.");
                request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
                return;
            }
            if (userDAO.existsByUsername(username)) {
                request.setAttribute("error", "This username is already taken. Please choose another.");
                request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
                return;
            }

            User user = new User();
            user.setFullName(fullName);
            user.setEmail(email);
            user.setUsername(username);
            user.setPasswordHash(PasswordUtil.hashPassword(password));

            userDAO.createUser(user);
            response.sendRedirect(request.getContextPath() + "/login?registered=true");
        } catch (SQLIntegrityConstraintViolationException e) {
            request.setAttribute("error", "An account with that email or username already exists.");
            request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
        } catch (SQLException e) {
            getServletContext().log("Database error during registration", e);
            request.setAttribute("error", "Unable to complete registration right now. Please try again later.");
            request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
        }
    }

    private String validateRegistrationInput(String fullName, String email, String username,
                                             String password, String confirmPassword) {
        if (!ValidationUtil.isValidFullName(fullName)) {
            return "Full name must be 2–100 characters and contain only letters, spaces, hyphens, or apostrophes.";
        }
        if (!ValidationUtil.isValidEmail(email)) {
            return "Please enter a valid email address.";
        }
        if (!ValidationUtil.isValidUsername(username)) {
            return "Username must be 3–50 characters, start with a letter or number, and use only letters, numbers, '.', '_', or '-'.";
        }
        String strengthError = PasswordUtil.validateStrength(password);
        if (strengthError != null) {
            return strengthError;
        }
        if (!password.equals(confirmPassword)) {
            return "Passwords do not match.";
        }
        return null;
    }
}
