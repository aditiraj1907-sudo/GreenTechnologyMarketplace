package com.green.servlet;

import com.green.dao.OrderDAO;
import com.green.dao.ProductDAO;
import com.green.dao.ReviewDAO;
import com.green.dao.UserDAO;
import com.green.dao.WishlistDAO;
import com.green.model.Order;
import com.green.model.Product;
import com.green.model.Review;
import com.green.util.ProfileSupport;
import com.green.util.Web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Customer area (the login filter already guarantees role = customer).
 *   GET  /customer/dashboard, /orders, /checkout, /success, /reviews, /wishlist, /profile
 *   POST /customer/checkout, /orders/cancel, /reviews/add, /wishlist/add, /wishlist/remove, /profile
 */
@WebServlet("/customer/*")
public class CustomerServlet extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final WishlistDAO wishlistDAO = new WishlistDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int customerId = Web.userId(request);
        String path = Web.subPath(request);

        switch (path) {
            case "/":
            case "/dashboard": {
                Map<String, Object> stats = orderDAO.getCustomerStats(customerId);
                List<Order> orders = orderDAO.getByCustomer(customerId);
                request.setAttribute("stats", stats);
                request.setAttribute("recentOrders",
                        orders.size() > 5 ? orders.subList(0, 5) : orders);
                request.setAttribute("wishlistCount", wishlistDAO.getProductIds(customerId).size());
                request.setAttribute("reviewCount", reviewDAO.getByCustomer(customerId).size());
                request.setAttribute("categories", productDAO.getCategories());
                request.setAttribute("activeTab", "dashboard");
                Web.forward(request, response, "customer/dashboard");
                break;
            }
            case "/orders":
                request.setAttribute("orders", orderDAO.getByCustomer(customerId));
                request.setAttribute("activeTab", "orders");
                Web.forward(request, response, "customer/orders");
                break;
            case "/checkout":
                showCheckout(request, response, customerId);
                break;
            case "/success": {
                Order order = orderDAO.getById(Web.intParam(request, "order", 0));
                if (order == null || order.getCustomerId() != customerId) {
                    Web.redirect(request, response, "/customer/orders");
                    return;
                }
                request.setAttribute("order", order);
                Web.forward(request, response, "customer/purchase-success");
                break;
            }
            case "/reviews":
                request.setAttribute("toReview", orderDAO.getProductsToReview(customerId));
                request.setAttribute("myReviews", reviewDAO.getByCustomer(customerId));
                request.setAttribute("selectedProduct", Web.intParam(request, "productId", 0));
                request.setAttribute("activeTab", "reviews");
                Web.forward(request, response, "customer/reviews");
                break;
            case "/wishlist":
                request.setAttribute("wishlist", wishlistDAO.getProducts(customerId));
                request.setAttribute("activeTab", "wishlist");
                Web.forward(request, response, "customer/wishlist");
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

        int customerId = Web.userId(request);
        String path = Web.subPath(request);

        switch (path) {
            case "/checkout":
                placeOrder(request, response, customerId);
                break;
            case "/orders/cancel": {
                String error = orderDAO.cancelByCustomer(Web.intParam(request, "orderId", 0), customerId);
                if (error == null) {
                    Web.flash(request, "success", "Your order was cancelled.");
                } else {
                    Web.flash(request, "error", error);
                }
                Web.redirect(request, response, "/customer/orders");
                break;
            }
            case "/reviews/add":
                addReview(request, response, customerId);
                break;
            case "/wishlist/add":
                wishlistDAO.add(customerId, Web.intParam(request, "productId", 0));
                Web.flash(request, "success", "Added to your wishlist.");
                Web.redirect(request, response,
                        Web.safePath(request.getParameter("returnTo"), "/customer/wishlist"));
                break;
            case "/wishlist/remove":
                wishlistDAO.remove(customerId, Web.intParam(request, "productId", 0));
                Web.flash(request, "info", "Removed from your wishlist.");
                Web.redirect(request, response,
                        Web.safePath(request.getParameter("returnTo"), "/customer/wishlist"));
                break;
            case "/profile":
                ProfileSupport.update(request, response, "/customer/profile");
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // ------------------------------------------------------------------

    private void showCheckout(HttpServletRequest request, HttpServletResponse response,
                              int customerId) throws ServletException, IOException {

        Product product = productDAO.getById(Web.intParam(request, "productId", 0));
        if (product == null || !"approved".equals(product.getStatus())) {
            Web.flash(request, "error", "That product is not available.");
            Web.redirect(request, response, "/products");
            return;
        }
        request.setAttribute("product", product);
        request.setAttribute("defaultAddress", new UserDAO().getUserById(customerId).getAddress());
        request.setAttribute("activeTab", "orders");
        Web.forward(request, response, "customer/checkout");
    }

    private void placeOrder(HttpServletRequest request, HttpServletResponse response,
                            int customerId) throws IOException {

        int productId = Web.intParam(request, "productId", 0);
        String back = "/customer/checkout?productId=" + productId;

        int quantity = Web.intParam(request, "quantity", 0);
        String payment = Web.param(request, "paymentMethod");
        String address = Web.param(request, "shippingAddress");

        if (quantity < 1 || quantity > 1000) {
            Web.flash(request, "error", "Please enter a valid quantity.");
            Web.redirect(request, response, back);
            return;
        }
        if (!payment.matches("cod|upi|card|netbanking")) {
            Web.flash(request, "error", "Please choose a payment method.");
            Web.redirect(request, response, back);
            return;
        }
        if (address.length() < 5 || address.length() > 255) {
            Web.flash(request, "error", "Please enter a shipping address (5-255 characters).");
            Web.redirect(request, response, back);
            return;
        }

        Order order = new Order();
        order.setCustomerId(customerId);
        order.setProductId(productId);
        order.setQuantity(quantity);
        order.setPaymentMethod(payment);
        order.setShippingAddress(address);

        String error = orderDAO.placeOrder(order);
        if (error != null) {
            Web.flash(request, "error", error);
            Web.redirect(request, response, back);
            return;
        }
        Web.redirect(request, response, "/customer/success?order=" + order.getId());
    }

    private void addReview(HttpServletRequest request, HttpServletResponse response,
                           int customerId) throws IOException {

        int productId = Web.intParam(request, "productId", 0);
        int rating = Web.intParam(request, "rating", 0);
        String comment = Web.param(request, "comment");

        String error = null;
        if (rating < 1 || rating > 5) {
            error = "Please choose a rating from 1 to 5 stars.";
        } else if (comment.isEmpty() || comment.length() > 2000) {
            error = "Please write a comment (up to 2000 characters).";
        } else if (!orderDAO.hasPurchased(customerId, productId)) {
            error = "You can only review products you have purchased.";
        } else if (reviewDAO.exists(customerId, productId)) {
            error = "You have already reviewed this product.";
        }

        if (error == null) {
            Review review = new Review();
            review.setCustomerId(customerId);
            review.setProductId(productId);
            review.setRating(rating);
            review.setComment(comment);
            if (reviewDAO.addReview(review)) {
                Web.flash(request, "success", "Thank you! Your review was submitted.");
            } else {
                error = "Could not save your review. Please try again.";
            }
        }
        if (error != null) {
            Web.flash(request, "error", error);
        }
        Web.redirect(request, response, "/customer/reviews");
    }
}
