package com.green.servlet;

import com.green.dao.UserDAO;
import com.green.model.User;
import com.green.util.PasswordUtil;
import com.green.util.Web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (Web.userId(request) > 0) {
            Web.redirect(request, response, Web.dashboardPath(Web.role(request)));
            return;
        }
        Web.forward(request, response, "login");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = Web.param(request, "email").toLowerCase();
        String password = request.getParameter("password");

        UserDAO userDAO = new UserDAO();
        User user = userDAO.getUserByEmail(email);

        if (user == null || !PasswordUtil.verify(password, user.getPassword())) {
            request.setAttribute("flashType", "error");
            request.setAttribute("flashMsg", "Invalid e-mail or password.");
            request.setAttribute("email", email);
            Web.forward(request, response, "login");
            return;
        }

        // old plain-text passwords are upgraded to a secure hash on first login
        if (PasswordUtil.isLegacy(user.getPassword())) {
            userDAO.updatePassword(user.getId(), PasswordUtil.hash(password));
        }

        // new session id after login (protects against session fixation)
        request.changeSessionId();
        HttpSession session = request.getSession();
        session.setAttribute("userId", user.getId());
        session.setAttribute("userName", user.getName());
        session.setAttribute("userRole", user.getRole());

        Web.redirect(request, response, Web.dashboardPath(user.getRole()));
    }
}
