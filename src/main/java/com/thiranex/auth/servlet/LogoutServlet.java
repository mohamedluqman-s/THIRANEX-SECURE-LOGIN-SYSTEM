package com.thiranex.auth.servlet;

import com.thiranex.auth.dao.RememberTokenDAO;
import com.thiranex.auth.util.RememberMeHelper;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Destroys the user's session and revokes any active Remember-Me token on logout.
 */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    private final RememberTokenDAO rememberTokenDAO = new RememberTokenDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        RememberMeHelper.revokeCurrentCookie(request, response, rememberTokenDAO);
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect(request.getContextPath() + "/login?loggedOut=true");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + "/dashboard");
    }
}
