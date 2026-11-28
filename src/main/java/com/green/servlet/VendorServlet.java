package com.green.servlet;

import com.green.dao.OrderDAO;
import com.green.dao.ProductDAO;
import com.green.dao.ReviewDAO;
import com.green.dao.SettingsDAO;
import com.green.model.Order;
import com.green.model.Product;
import com.green.model.Review;
import com.green.model.SalesSummary;
import com.green.util.ProfileSupport;
import com.green.util.Web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Vendor area (the login filter already guarantees role = vendor).
 *   GET  /vendor/dashboard, /products, /products/new, /products/edit?id=, /orders,
 *        /reviews, /sales, /profile
 *   POST /vendor/products/save, /products/delete, /orders/status, /reviews/respond, /profile
 */
@WebServlet("/vendor/*")
public class VendorServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int vendorId = Web.userId(request);
        String path = Web.subPath(request);

        switch (path) {
            case "/":
            case "/dashboard": {
                List<Product> products = productDAO.getByVendor(vendorId);
                List<Product> lowStock = new ArrayList<>();
                int approved = 0;
                int pending = 0;
                for (Product p : products) {
                    if ("approved".equals(p.getStatus())) {
                        approved++;
                    } else if ("pending".equals(p.getStatus())) {
                        pending++;
                    }
                    if (p.getStock() <= 5) {
                        lowStock.add(p);
                    }
                }
                List<Order> orders = orderDAO.getByVendor(vendorId);
                int unanswered = 0;
                for (Review r : reviewDAO.getByVendor(vendorId)) {
                    if (r.getVendorResponse() == null) {
                        unanswered++;
                    }
                }
                request.setAttribute("stats", orderDAO.getVendorStats(vendorId));
                request.setAttribute("productCount", products.size());
                request.setAttribute("approvedCount", approved);
                request.setAttribute("pendingCount", pending);
                request.setAttribute("lowStock", lowStock);
                request.setAttribute("recentOrders", orders.size() > 5 ? orders.subList(0, 5) : orders);
                request.setAttribute("unansweredReviews", unanswered);
                request.setAttribute("activeTab", "dashboard");
                Web.forward(request, response, "vendor/dashboard");
                break;
            }
            case "/products":
                request.setAttribute("products", productDAO.getByVendor(vendorId));
                request.setAttribute("activeTab", "products");
                Web.forward(request, response, "vendor/products");
                break;
            case "/products/new":
                request.setAttribute("activeTab", "products");
                Web.forward(request, response, "vendor/product-form");
                break;
            case "/products/edit": {
                Product product = productDAO.getById(Web.intParam(request, "id", 0));
                if (product == null || product.getVendorId() != vendorId) {
                    Web.flash(request, "error", "Product not found.");
                    Web.redirect(request, response, "/vendor/products");
                    return;
                }
                request.setAttribute("product", product);
                request.setAttribute("activeTab", "products");
                Web.forward(request, response, "vendor/product-form");
                break;
            }
            case "/orders":
                request.setAttribute("orders", orderDAO.getByVendor(vendorId));
                request.setAttribute("statuses", OrderDAO.STATUSES);
                request.setAttribute("activeTab", "orders");
                Web.forward(request, response, "vendor/orders");
                break;
            case "/reviews":
                request.setAttribute("reviews", reviewDAO.getByVendor(vendorId));
                request.setAttribute("activeTab", "reviews");
                Web.forward(request, response, "vendor/reviews");
                break;
            case "/sales": {
                List<SalesSummary> rows = orderDAO.getSalesByVendor(vendorId);
                double max = 0;
                for (SalesSummary row : rows) {
                    max = Math.max(max, row.getRevenue());
                }
                request.setAttribute("sales", rows);
                request.setAttribute("maxRevenue", max);
                request.setAttribute("stats", orderDAO.getVendorStats(vendorId));
                request.setAttribute("activeTab", "sales");
                Web.forward(request, response, "vendor/sales");
                break;
            }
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

        int vendorId = Web.userId(request);
        String path = Web.subPath(request);

        switch (path) {
            case "/products/save":
                saveProduct(request, response, vendorId);
                break;
            case "/products/delete": {
                boolean deleted = productDAO.deleteProduct(Web.intParam(request, "id", 0), vendorId);
                if (deleted) {
                    Web.flash(request, "success", "Product deleted.");
                } else {
                    Web.flash(request, "error", "This product could not be deleted because it "
                            + "already has orders. Set its stock to 0 instead.");
                }
                Web.redirect(request, response, "/vendor/products");
                break;
            }
            case "/orders/status": {
                String error = orderDAO.updateStatus(Web.intParam(request, "orderId", 0),
                        Web.param(request, "status"), vendorId);
                if (error == null) {
                    Web.flash(request, "success", "Order status updated.");
                } else {
                    Web.flash(request, "error", error);
                }
                Web.redirect(request, response, "/vendor/orders");
                break;
            }
            case "/reviews/respond": {
                String text = Web.param(request, "response");
                if (text.isEmpty() || text.length() > 2000) {
                    Web.flash(request, "error", "Please write a response (up to 2000 characters).");
                } else if (reviewDAO.respond(Web.intParam(request, "reviewId", 0), vendorId, text)) {
                    Web.flash(request, "success", "Your response was saved.");
                } else {
                    Web.flash(request, "error", "You can only respond to reviews of your own products.");
                }
                Web.redirect(request, response, "/vendor/reviews");
                break;
            }
            case "/profile":
                ProfileSupport.update(request, response, "/vendor/profile");
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void saveProduct(HttpServletRequest request, HttpServletResponse response,
                             int vendorId) throws ServletException, IOException {

        int id = Web.intParam(request, "id", 0);
        String name = Web.param(request, "name");
        String description = Web.param(request, "description");
        String category = Web.param(request, "category");
        double price = Web.doubleParam(request, "price", -1);
        int stock = Web.intParam(request, "stock", -1);

        String error = null;
        if (name.isEmpty() || name.length() > 100) {
            error = "Product name is required (up to 100 characters).";
        } else if (description.isEmpty() || description.length() > 5000) {
            error = "Description is required (up to 5000 characters).";
        } else if (category.isEmpty() || category.length() > 50) {
            error = "Category is required (up to 50 characters).";
        } else if (price < 0 || price > 99999999.99) {
            error = "Please enter a valid price.";
        } else if (stock < 0) {
            error = "Please enter a valid stock quantity (0 or more).";
        }

        Product existing = null;
        if (error == null && id > 0) {
            existing = productDAO.getById(id);
            if (existing == null || existing.getVendorId() != vendorId) {
                error = "Product not found.";
            }
        }

        if (error != null) {
            Web.flash(request, "error", error);
            Web.redirect(request, response,
                    id > 0 ? "/vendor/products/edit?id=" + id : "/vendor/products/new");
            return;
        }

        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setDescription(description);
        product.setCategory(category);
        product.setPrice(price);
        product.setStock(stock);
        product.setVendorId(vendorId);

        boolean autoApprove = SettingsDAO.isTrue("auto_approve_products");

        if (existing == null) {
            product.setStatus(autoApprove ? "approved" : "pending");
            if (productDAO.addProduct(product)) {
                Web.flash(request, "success", autoApprove
                        ? "Product listed and published."
                        : "Product submitted. It will appear in the marketplace once the admin approves it.");
                Web.redirect(request, response, "/vendor/products");
            } else {
                Web.flash(request, "error", "Failed to add the product. Please try again.");
                Web.redirect(request, response, "/vendor/products/new");
            }
            return;
        }

        // Changing the listing details needs a new approval; changing only the stock does not.
        boolean detailsChanged = !name.equals(existing.getName())
                || !description.equals(existing.getDescription())
                || !category.equals(existing.getCategory())
                || Math.abs(price - existing.getPrice()) > 0.0001;
        if (detailsChanged) {
            product.setStatus(autoApprove ? "approved" : "pending");
        } else {
            product.setStatus(existing.getStatus());
        }

        if (productDAO.updateProduct(product)) {
            Web.flash(request, "success", detailsChanged && !autoApprove
                    ? "Product updated. It is waiting for admin approval again."
                    : "Product updated.");
        } else {
            Web.flash(request, "error", "Failed to update the product. Please try again.");
        }
        Web.redirect(request, response, "/vendor/products");
    }
}
