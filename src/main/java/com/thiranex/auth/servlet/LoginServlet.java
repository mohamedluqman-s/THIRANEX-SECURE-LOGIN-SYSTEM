package com.thiranex.auth.servlet;

import com.thiranex.auth.dao.LoginAttemptDAO;
import com.thiranex.auth.dao.RememberTokenDAO;
import com.thiranex.auth.dao.UserDAO;
import com.thiranex.auth.model.User;
import com.thiranex.auth.util.CsrfUtil;
import com.thiranex.auth.util.PasswordUtil;
import com.thiranex.auth.util.RememberMeHelper;
import com.thiranex.auth.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Optional;

/**
 * Handles user authentication with BCrypt verification, throttling, session fixation protection,
 * optional TOTP 2FA challenge, and secure Remember-Me cookies.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final LoginAttemptDAO loginAttemptDAO = new LoginAttemptDAO();
    private final RememberTokenDAO rememberTokenDAO = new RememberTokenDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("authenticatedUser") != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String rawIdentifier = ValidationUtil.trimOrEmpty(request.getParameter("identifier"));
        String identifier = rawIdentifier.toLowerCase(Locale.ROOT);
        String password = request.getParameter("password");
        boolean rememberMe = "on".equalsIgnoreCase(request.getParameter("rememberMe"))
                || "true".equalsIgnoreCase(request.getParameter("rememberMe"));
        String clientIp = ValidationUtil.extractClientIp(request);

        request.setAttribute("identifier", rawIdentifier);

        if (identifier.isEmpty() || password == null || password.isEmpty()) {
            request.setAttribute("error", "Please enter your email/username and password.");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        try {
            if (loginAttemptDAO.isThrottled(identifier, clientIp)) {
                request.setAttribute("error",
                        "Too many failed login attempts. Please wait "
                                + LoginAttemptDAO.LOCKOUT_WINDOW_MINUTES + " minutes before trying again.");
                request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
                return;
            }

            Optional<User> optUser = userDAO.findByEmailOrUsername(identifier);
            boolean validCredentials = optUser.isPresent()
                    && optUser.get().isActive()
                    && PasswordUtil.verifyPassword(password, optUser.get().getPasswordHash());

            if (!validCredentials) {
                loginAttemptDAO.recordAttempt(identifier, clientIp, false);
                request.setAttribute("error", "Invalid username/email or password.");
                request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
                return;
            }

            User user = optUser.get();
            loginAttemptDAO.recordAttempt(identifier, clientIp, true);
            loginAttemptDAO.clearRecentFailedAttempts(identifier);

            HttpSession session = request.getSession(true);
            request.changeSessionId();
            CsrfUtil.rotateToken(session);

            if (user.isTotpEnabled()) {
                session.setAttribute("pending2faUserId", user.getId());
                session.setAttribute("pending2faRememberMe", rememberMe);
                response.sendRedirect(request.getContextPath() + "/verify-2fa");
                return;
            }

            completeLogin(request, response, session, user, rememberMe);
        } catch (SQLException e) {
            getServletContext().log("Database error during login", e);
            request.setAttribute("error", "Unable to sign in right now. Please try again later.");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
        }
    }

    public void completeLogin(HttpServletRequest request, HttpServletResponse response,
                              HttpSession session, User user, boolean rememberMe)
            throws SQLException, IOException {
        userDAO.updateLastLogin(user.getId());
        User refreshed = userDAO.findById(user.getId()).orElse(user);
        session.setAttribute("authenticatedUser", refreshed);
        if (rememberMe) {
            RememberMeHelper.issueCookie(request, response, refreshed.getId(), rememberTokenDAO);
        }
        response.sendRedirect(request.getContextPath() + "/dashboard");
    }
}
