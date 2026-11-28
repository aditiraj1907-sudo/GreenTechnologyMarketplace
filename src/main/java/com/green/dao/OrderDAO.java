package com.green.dao;

import com.green.model.Order;
import com.green.model.Product;
import com.green.model.SalesSummary;
import com.green.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OrderDAO {

    public static final String[] STATUSES =
            {"pending", "confirmed", "shipped", "delivered", "cancelled"};

    private static final String BASE_SELECT =
            "SELECT o.*, p.name AS product_name, p.vendor_id AS vendor_id, c.name AS customer_name "
          + "FROM orders o "
          + "JOIN products p ON o.product_id = p.id "
          + "JOIN users c ON o.customer_id = c.id ";

    private Order map(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setCustomerId(rs.getInt("customer_id"));
        order.setProductId(rs.getInt("product_id"));
        order.setQuantity(rs.getInt("quantity"));
        order.setTotalPrice(rs.getDouble("total_price"));
        order.setOrderDate(rs.getTimestamp("order_date"));
        order.setStatus(rs.getString("status"));
        order.setPaymentMethod(rs.getString("payment_method"));
        order.setShippingAddress(rs.getString("shipping_address"));
        order.setProductName(rs.getString("product_name"));
        order.setCustomerName(rs.getString("customer_name"));
        order.setVendorId(rs.getInt("vendor_id"));
        return order;
    }

    private List<Order> query(String sql, int param) {
        List<Order> orders = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (param > 0) {
                ps.setInt(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(map(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    // ------------------------------------------------------------------
    // Placing an order (price and stock are checked on the server)
    // ------------------------------------------------------------------

    /**
     * Places an order inside one transaction: checks the product, calculates the
     * total from the real price, saves the order and reduces the stock.
     * @return null on success, otherwise a message that can be shown to the customer
     */
    public String placeOrder(Order order) {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                double price;
                int stock;
                String status;

                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT price, stock, status FROM products WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, order.getProductId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            c.rollback();
                            return "Product not found.";
                        }
                        price = rs.getDouble("price");
                        stock = rs.getInt("stock");
                        status = rs.getString("status");
                    }
                }

                if (!"approved".equals(status)) {
                    c.rollback();
                    return "This product is not available for purchase.";
                }
                if (order.getQuantity() < 1) {
                    c.rollback();
                    return "Quantity must be at least 1.";
                }
                if (stock < order.getQuantity()) {
                    c.rollback();
                    return stock == 0 ? "Sorry, this product is out of stock."
                                      : "Only " + stock + " left in stock.";
                }

                double total = Math.round(price * order.getQuantity() * 100.0) / 100.0;

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO orders (customer_id, product_id, quantity, total_price, "
                      + "status, payment_method, shipping_address) VALUES (?, ?, ?, ?, 'pending', ?, ?)",
                        PreparedStatement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, order.getCustomerId());
                    ps.setInt(2, order.getProductId());
                    ps.setInt(3, order.getQuantity());
                    ps.setDouble(4, total);
                    ps.setString(5, order.getPaymentMethod());
                    ps.setString(6, order.getShippingAddress());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            order.setId(keys.getInt(1));
                        }
                    }
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE products SET stock = stock - ? WHERE id = ?")) {
                    ps.setInt(1, order.getQuantity());
                    ps.setInt(2, order.getProductId());
                    ps.executeUpdate();
                }

                c.commit();
                order.setTotalPrice(total);
                order.setStatus("pending");
                return null;

            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Could not place the order. Please try again.";
        }
    }

    // ------------------------------------------------------------------
    // Reading orders
    // ------------------------------------------------------------------

    public Order getById(int id) {
        List<Order> list = query(BASE_SELECT + "WHERE o.id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<Order> getByCustomer(int customerId) {
        return query(BASE_SELECT + "WHERE o.customer_id = ? ORDER BY o.id DESC", customerId);
    }

    public List<Order> getByVendor(int vendorId) {
        return query(BASE_SELECT + "WHERE p.vendor_id = ? ORDER BY o.id DESC", vendorId);
    }

    public List<Order> getAll() {
        return query(BASE_SELECT + "ORDER BY o.id DESC", 0);
    }

    public List<Order> getRecent(int limit) {
        return query(BASE_SELECT + "ORDER BY o.id DESC LIMIT " + Math.max(1, limit), 0);
    }

    // ------------------------------------------------------------------
    // Changing the status of an order
    // ------------------------------------------------------------------

    /**
     * Vendor / admin status change. A vendor (vendorId > 0) can only change orders of his
     * own products; the admin passes 0. Cancelling gives the stock back.
     * @return null on success, otherwise an error message
     */
    public String updateStatus(int orderId, String newStatus, int vendorId) {
        boolean valid = false;
        for (String s : STATUSES) {
            valid |= s.equals(newStatus);
        }
        if (!valid) {
            return "Invalid status.";
        }
        return changeStatus(orderId, newStatus, vendorId, 0);
    }

    /** A customer may cancel only his own order, and only while it is still pending. */
    public String cancelByCustomer(int orderId, int customerId) {
        return changeStatus(orderId, "cancelled", 0, customerId);
    }

    private String changeStatus(int orderId, String newStatus, int vendorId, int customerId) {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                String oldStatus;
                int productId;
                int quantity;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT o.status, o.product_id, o.quantity, o.customer_id, p.vendor_id "
                      + "FROM orders o JOIN products p ON o.product_id = p.id "
                      + "WHERE o.id = ? FOR UPDATE")) {
                    ps.setInt(1, orderId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            c.rollback();
                            return "Order not found.";
                        }
                        if (vendorId > 0 && rs.getInt("vendor_id") != vendorId) {
                            c.rollback();
                            return "You can only manage orders for your own products.";
                        }
                        if (customerId > 0) {
                            if (rs.getInt("customer_id") != customerId) {
                                c.rollback();
                                return "Order not found.";
                            }
                            if (!"pending".equals(rs.getString("status"))) {
                                c.rollback();
                                return "Only pending orders can be cancelled.";
                            }
                        }
                        oldStatus = rs.getString("status");
                        productId = rs.getInt("product_id");
                        quantity = rs.getInt("quantity");
                    }
                }

                if ("cancelled".equals(oldStatus) || "delivered".equals(oldStatus)) {
                    c.rollback();
                    return "A " + oldStatus + " order cannot be changed.";
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE orders SET status = ? WHERE id = ?")) {
                    ps.setString(1, newStatus);
                    ps.setInt(2, orderId);
                    ps.executeUpdate();
                }

                if ("cancelled".equals(newStatus)) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE products SET stock = stock + ? WHERE id = ?")) {
                        ps.setInt(1, quantity);
                        ps.setInt(2, productId);
                        ps.executeUpdate();
                    }
                }

                c.commit();
                return null;

            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Could not update the order. Please try again.";
        }
    }

    // ------------------------------------------------------------------
    // Reviews: which products did a customer buy?
    // ------------------------------------------------------------------

    public boolean hasPurchased(int customerId, int productId) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT 1 FROM orders WHERE customer_id = ? AND product_id = ? "
                   + "AND status <> 'cancelled' LIMIT 1")) {
            ps.setInt(1, customerId);
            ps.setInt(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Products the customer bought and has not reviewed yet (id and name only). */
    public List<Product> getProductsToReview(int customerId) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT DISTINCT p.id, p.name FROM orders o JOIN products p ON o.product_id = p.id "
                   + "WHERE o.customer_id = ? AND o.status <> 'cancelled' "
                   + "AND NOT EXISTS (SELECT 1 FROM reviews r "
                   + "WHERE r.customer_id = o.customer_id AND r.product_id = p.id) "
                   + "ORDER BY p.name";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Product product = new Product();
                    product.setId(rs.getInt("id"));
                    product.setName(rs.getString("name"));
                    products.add(product);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    // ------------------------------------------------------------------
    // Statistics and reports
    // ------------------------------------------------------------------

    /** orders, pending, revenue (cancelled orders are not counted as revenue). */
    public Map<String, Object> getAdminStats() {
        return stats("SELECT COUNT(*) AS orders, "
                   + "COALESCE(SUM(status = 'pending'), 0) AS pending, "
                   + "COALESCE(SUM(CASE WHEN status <> 'cancelled' THEN total_price END), 0) AS revenue "
                   + "FROM orders", 0);
    }

    /** orders, pending, units, revenue for one vendor. */
    public Map<String, Object> getVendorStats(int vendorId) {
        return stats("SELECT COUNT(*) AS orders, "
                   + "COALESCE(SUM(o.status = 'pending'), 0) AS pending, "
                   + "COALESCE(SUM(CASE WHEN o.status <> 'cancelled' THEN o.quantity END), 0) AS units, "
                   + "COALESCE(SUM(CASE WHEN o.status <> 'cancelled' THEN o.total_price END), 0) AS revenue "
                   + "FROM orders o JOIN products p ON o.product_id = p.id WHERE p.vendor_id = ?",
                   vendorId);
    }

    /** orders, pending for one customer. */
    public Map<String, Object> getCustomerStats(int customerId) {
        return stats("SELECT COUNT(*) AS orders, "
                   + "COALESCE(SUM(status = 'pending'), 0) AS pending "
                   + "FROM orders WHERE customer_id = ?", customerId);
    }

    private Map<String, Object> stats(String sql, int param) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("orders", 0L);
        result.put("pending", 0L);
        result.put("units", 0L);
        result.put("revenue", 0.0);
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (param > 0) {
                ps.setInt(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int columns = rs.getMetaData().getColumnCount();
                    for (int i = 1; i <= columns; i++) {
                        String label = rs.getMetaData().getColumnLabel(i);
                        if ("revenue".equals(label)) {
                            result.put(label, rs.getDouble(i));
                        } else {
                            result.put(label, rs.getLong(i));
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    /** Sales per product for the vendor sales report (cancelled orders excluded). */
    public List<SalesSummary> getSalesByVendor(int vendorId) {
        List<SalesSummary> rows = new ArrayList<>();
        String sql = "SELECT p.id, p.name, COALESCE(SUM(o.quantity), 0) AS units, "
                   + "COUNT(o.id) AS orders_count, COALESCE(SUM(o.total_price), 0) AS revenue "
                   + "FROM products p LEFT JOIN orders o ON o.product_id = p.id AND o.status <> 'cancelled' "
                   + "WHERE p.vendor_id = ? GROUP BY p.id, p.name ORDER BY revenue DESC, p.name";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, vendorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SalesSummary row = new SalesSummary();
                    row.setProductId(rs.getInt("id"));
                    row.setProductName(rs.getString("name"));
                    row.setUnitsSold(rs.getInt("units"));
                    row.setOrdersCount(rs.getInt("orders_count"));
                    row.setRevenue(rs.getDouble("revenue"));
                    rows.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rows;
    }
}
