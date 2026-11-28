package com.green.servlet;

import com.green.dao.OrderDAO;
import com.green.dao.ProductDAO;
import com.green.dao.ReviewDAO;
import com.green.dao.SettingsDAO;
import com.green.dao.UserDAO;
import com.green.model.User;
import com.green.util.PasswordUtil;
import com.green.util.ProfileSupport;
import com.green.util.Web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Admin area (the login filter already guarantees role = admin).
 *   GET  /admin/dashboard, /users, /products, /orders, /reviews, /settings, /profile
 *   POST /admin/users/save, /users/delete, /products/status, /orders/status,
 *        /reviews/delete, /settings, /profile
 */
@WebServlet("/admin/*")
public class AdminServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = Web.subPath(request);

        switch (path) {
            case "/":
            case "/dashboard":
                request.setAttribute("userCounts", userDAO.countByRole());
                request.setAttribute("productCounts", productDAO.countByStatus());
                request.setAttribute("stats", orderDAO.getAdminStats());
                request.setAttribute("reviewCount", reviewDAO.countAll());
                request.setAttribute("pendingProducts", productDAO.getAll("pending"));
                request.setAttribute("recentOrders", orderDAO.getRecent(5));
                request.setAttribute("recentReviews", reviewDAO.getRecent(5));
                request.setAttribute("activeTab", "dashboard");
                Web.forward(request, response, "admin/dashboard");
                break;
            case "/users": {
                int editId = Web.intParam(request, "edit", 0);
                if (editId > 0) {
                    request.setAttribute("editUser", userDAO.getUserById(editId));
                }
                request.setAttribute("users", userDAO.getAllUsers());
                request.setAttribute("activeTab", "users");
                Web.forward(request, response, "admin/users");
                break;
            }
            case "/products": {
                String status = Web.param(request, "status");
                if (!status.matches("pending|approved|rejected")) {
                    status = "";
                }
                request.setAttribute("products", productDAO.getAll(status));
                request.setAttribute("statusFilter", status);
                request.setAttribute("activeTab", "products");
                Web.forward(request, response, "admin/products");
                break;
            }
            case "/orders":
                request.setAttribute("orders", orderDAO.getAll());
                request.setAttribute("statuses", OrderDAO.STATUSES);
                request.setAttribute("activeTab", "orders");
                Web.forward(request, response, "admin/orders");
                break;
            case "/reviews":
                request.setAttribute("reviews", reviewDAO.getAll());
                request.setAttribute("activeTab", "reviews");
                Web.forward(request, response, "admin/reviews");
                break;
            case "/settings":
                request.setAttribute("activeTab", "settings");
                Web.forward(request, response, "admin/settings");
                break;
            case "/profile":
                ProfileSupport.show(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = Web.subPath(request);

        switch (path) {
            case "/users/save":
                saveUser(request, response);
                break;
            case "/users/delete":
                deleteUser(request, response);
                break;
            case "/products/status": {
                String status = Web.param(request, "status");
                if (!status.matches("pending|approved|rejected")) {
                    Web.flash(request, "error", "Invalid product status.");
                } else if (productDAO.updateStatus(Web.intParam(request, "productId", 0), status)) {
                    Web.flash(request, "success", "Product " + status + " successfully.");
                } else {
                    Web.flash(request, "error", "Product not found.");
                }
                Web.redirect(request, response,
                        Web.safePath(request.getParameter("returnTo"), "/admin/products"));
                break;
            }
            case "/orders/status": {
                String error = orderDAO.updateStatus(Web.intParam(request, "orderId", 0),
                        Web.param(request, "status"), 0);
                if (error == null) {
                    Web.flash(request, "success", "Order status updated.");
                } else {
                    Web.flash(request, "error", error);
                }
                Web.redirect(request, response, "/admin/orders");
                break;
            }
            case "/reviews/delete":
                if (reviewDAO.delete(Web.intParam(request, "reviewId", 0))) {
                    Web.flash(request, "success", "Review deleted.");
                } else {
                    Web.flash(request, "error", "Review not found.");
                }
                Web.redirect(request, response, "/admin/reviews");
                break;
            case "/settings":
                saveSettings(request, response);
                break;
            case "/profile":
                ProfileSupport.update(request, response, "/admin/profile");
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // ------------------------------------------------------------------

    private void saveUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int id = Web.intParam(request, "id", 0);
        String name = Web.param(request, "name");
        String email = Web.param(request, "email").toLowerCase();
        String role = Web.param(request, "role");
        String phone = Web.param(request, "phone");
        String address = Web.param(request, "address");
        String password = request.getParameter("password");
        boolean hasPassword = password != null && !password.isEmpty();

        String back = id > 0 ? "/admin/users?edit=" + id : "/admin/users";

        String error = null;
        if (name.isEmpty() || name.length() > 100) {
            error = "Name is required (up to 100 characters).";
        } else if (!Web.isEmail(email)) {
            error = "Please enter a valid e-mail address.";
        } else if (!role.matches("admin|vendor|customer")) {
            error = "Please choose a valid role.";
        } else if (phone.length() > 20 || address.length() > 255) {
            error = "Phone or address is too long.";
        } else if ((id == 0 || hasPassword) && (password == null || password.length() < 6)) {
            error = "The password must be at least 6 characters.";
        } else if (userDAO.emailExists(email, id)) {
            error = "Another account already uses this e-mail.";
        }

        User existing = null;
        if (error == null && id > 0) {
            existing = userDAO.getUserById(id);
            if (existing == null) {
                error = "User not found.";
            } else if (id == Web.userId(request) && !"admin".equals(role)) {
                error = "You cannot remove your own admin role.";
            }
        }

        if (error != null) {
            Web.flash(request, "error", error);
            Web.redirect(request, response, back);
            return;
        }

        User user = new User();
        user.setId(id);
        user.setName(name);
        user.setEmail(email);
        user.setRole(role);
        user.setPhone(phone);
        user.setAddress(address);

        boolean ok;
        if (id == 0) {
            user.setPassword(PasswordUtil.hash(password));
            ok = userDAO.addUser(user);
        } else {
            ok = userDAO.updateUser(user);
            if (ok && hasPassword) {
                userDAO.updatePassword(id, PasswordUtil.hash(password));
            }
            if (ok && id == Web.userId(request)) {
                request.getSession().setAttribute("userName", name);
            }
        }

        if (ok) {
            Web.flash(request, "success", id == 0 ? "User created successfully."
                                                   : "User updated successfully.");
            Web.redirect(request, response, "/admin/users");
        } else {
            Web.flash(request, "error", "Could not save the user. Please try again.");
            Web.redirect(request, response, back);
        }
    }

    private void deleteUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int id = Web.intParam(request, "id", 0);
        if (id == Web.userId(request)) {
            Web.flash(request, "error", "You cannot delete your own account.");
        } else if (userDAO.deleteUser(id)) {
            Web.flash(request, "success", "User deleted successfully.");
        } else {
            Web.flash(request, "error",
                    "This user could not be deleted because he has orders in the system.");
        }
        Web.redirect(request, response, "/admin/users");
    }

    private void saveSettings(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String siteName = Web.param(request, "site_name");
        String tagline = Web.param(request, "tagline");
        String supportEmail = Web.param(request, "support_email");
        String currency = Web.param(request, "currency_symbol");

        if (siteName.isEmpty() || siteName.length() > 100 || tagline.length() > 200) {
            Web.flash(request, "error", "Please enter a site name (up to 100 characters).");
        } else if (!Web.isEmail(supportEmail)) {
            Web.flash(request, "error", "Please enter a valid support e-mail address.");
        } else if (currency.isEmpty() || currency.length() > 5) {
            Web.flash(request, "error", "Please enter a currency symbol (up to 5 characters).");
        } else {
            Map<String, String> values = new LinkedHashMap<>();
            values.put("site_name", siteName);
            values.put("tagline", tagline);
            values.put("support_email", supportEmail);
            values.put("currency_symbol", currency);
            values.put("allow_registration",
                    request.getParameter("allow_registration") != null ? "true" : "false");
            values.put("auto_approve_products",
                    request.getParameter("auto_approve_products") != null ? "true" : "false");

            if (SettingsDAO.save(values)) {
                Web.flash(request, "success", "Settings updated successfully.");
            } else {
                Web.flash(request, "error", "Could not save the settings. Please try again.");
            }
        }
        Web.redirect(request, response, "/admin/settings");
    }
}
