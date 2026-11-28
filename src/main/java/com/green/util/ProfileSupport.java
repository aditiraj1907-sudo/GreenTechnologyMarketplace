package com.green.util;

import com.green.dao.UserDAO;
import com.green.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** "My profile" page and update, shared by the admin, vendor and customer dashboards. */
public final class ProfileSupport {

    private ProfileSupport() {
    }

    public static void show(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = new UserDAO().getUserById(Web.userId(request));
        if (user == null) {
            Web.redirect(request, response, "/logout");
            return;
        }
        request.setAttribute("profileUser", user);
        request.setAttribute("activeTab", "profile");
        Web.forward(request, response, "profile");
    }

    public static void update(HttpServletRequest request, HttpServletResponse response,
                              String backPath) throws IOException {
        UserDAO dao = new UserDAO();
        User user = dao.getUserById(Web.userId(request));
        if (user == null) {
            Web.redirect(request, response, "/logout");
            return;
        }

        String name = Web.param(request, "name");
        String email = Web.param(request, "email").toLowerCase();
        String phone = Web.param(request, "phone");
        String address = Web.param(request, "address");
        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (name.isEmpty() || name.length() > 100) {
            Web.flash(request, "error", "Please enter your name (up to 100 characters).");
            Web.redirect(request, response, backPath);
            return;
        }
        if (!Web.isEmail(email)) {
            Web.flash(request, "error", "Please enter a valid e-mail address.");
            Web.redirect(request, response, backPath);
            return;
        }
        if (dao.emailExists(email, user.getId())) {
            Web.flash(request, "error", "That e-mail address is already used by another account.");
            Web.redirect(request, response, backPath);
            return;
        }
        if (phone.length() > 20 || address.length() > 255) {
            Web.flash(request, "error", "Phone or address is too long.");
            Web.redirect(request, response, backPath);
            return;
        }

        boolean changePassword = newPassword != null && !newPassword.isEmpty();
        if (changePassword) {
            if (!PasswordUtil.verify(currentPassword, user.getPassword())) {
                Web.flash(request, "error", "Your current password is not correct.");
                Web.redirect(request, response, backPath);
                return;
            }
            if (newPassword.length() < 6) {
                Web.flash(request, "error", "The new password must be at least 6 characters.");
                Web.redirect(request, response, backPath);
                return;
            }
            if (!newPassword.equals(confirmPassword)) {
                Web.flash(request, "error", "The new password and its confirmation do not match.");
                Web.redirect(request, response, backPath);
                return;
            }
        }

        user.setName(name);
        user.setEmail(email);
        user.setPhone(phone);
        user.setAddress(address);

        if (!dao.updateProfile(user)) {
            Web.flash(request, "error", "Could not save your profile. Please try again.");
            Web.redirect(request, response, backPath);
            return;
        }
        if (changePassword) {
            dao.updatePassword(user.getId(), PasswordUtil.hash(newPassword));
        }

        request.getSession().setAttribute("userName", name);
        Web.flash(request, "success", changePassword
                ? "Profile and password updated." : "Profile updated successfully.");
        Web.redirect(request, response, backPath);
    }
}
