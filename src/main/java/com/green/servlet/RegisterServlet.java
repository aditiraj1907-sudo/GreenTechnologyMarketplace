package com.green.servlet;

import com.green.dao.SettingsDAO;
import com.green.dao.UserDAO;
import com.green.model.User;
import com.green.util.PasswordUtil;
import com.green.util.Web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Sign up as a customer or a vendor. Admin accounts are created by an admin only. */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SettingsDAO.isTrue("allow_registration")) {
            Web.flash(request, "error", "New registrations are currently closed.");
            Web.redirect(request, response, "/login");
            return;
        }
        Web.forward(request, response, "register");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SettingsDAO.isTrue("allow_registration")) {
            Web.flash(request, "error", "New registrations are currently closed.");
            Web.redirect(request, response, "/login");
            return;
        }

        String name = Web.param(request, "name");
        String email = Web.param(request, "email").toLowerCase();
        String password = request.getParameter("password");
        String role = Web.param(request, "role");

        String error = null;
        if (name.isEmpty() || name.length() > 100) {
            error = "Please enter your name (up to 100 characters).";
        } else if (!Web.isEmail(email)) {
            error = "Please enter a valid e-mail address.";
        } else if (password == null || password.length() < 6) {
            error = "The password must be at least 6 characters.";
        } else if (!"customer".equals(role) && !"vendor".equals(role)) {
            error = "Please choose Customer or Vendor.";
        }

        UserDAO userDAO = new UserDAO();
        if (error == null && userDAO.emailExists(email, 0)) {
            error = "An account with this e-mail already exists. Please log in.";
        }

        if (error != null) {
            request.setAttribute("flashType", "error");
            request.setAttribute("flashMsg", error);
            request.setAttribute("name", name);
            request.setAttribute("email", email);
            request.setAttribute("role", role);
            Web.forward(request, response, "register");
            return;
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(PasswordUtil.hash(password));
        user.setRole(role);

        if (userDAO.addUser(user)) {
            Web.flash(request, "success", "Registration successful! Please log in.");
            Web.redirect(request, response, "/login");
        } else {
            request.setAttribute("flashType", "error");
            request.setAttribute("flashMsg", "Registration failed. Please try again.");
            Web.forward(request, response, "register");
        }
    }
}
