package com.thiranex.auth.servlet;

import com.thiranex.auth.dao.UserDAO;
import com.thiranex.auth.model.User;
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
 * Displays the authenticated user's security dashboard.
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User sessionUser = (session != null) ? (User) session.getAttribute("authenticatedUser") : null;
        if (sessionUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            Optional<User> freshUser = userDAO.findById(sessionUser.getId());
            if (freshUser.isEmpty() || !freshUser.get().isActive()) {
                session.invalidate();
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            session.setAttribute("authenticatedUser", freshUser.get());
            request.setAttribute("user", freshUser.get());
            request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
        } catch (SQLException e) {
            getServletContext().log("Database error loading dashboard", e);
            request.setAttribute("errorTitle", "Service Temporarily Unavailable");
            request.setAttribute("errorMessage", "Unable to load your dashboard right now. Please try again.");
            request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
        }
    }
}
