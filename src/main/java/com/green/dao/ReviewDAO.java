package com.green.dao;

import com.green.model.Review;
import com.green.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    private static final String BASE_SELECT =
            "SELECT r.*, c.name AS customer_name, p.name AS product_name "
          + "FROM reviews r "
          + "JOIN users c ON r.customer_id = c.id "
          + "JOIN products p ON r.product_id = p.id ";

    private Review map(ResultSet rs) throws SQLException {
        Review review = new Review();
        review.setId(rs.getInt("id"));
        review.setCustomerId(rs.getInt("customer_id"));
        review.setProductId(rs.getInt("product_id"));
        review.setRating(rs.getInt("rating"));
        review.setComment(rs.getString("comment"));
        review.setReviewDate(rs.getTimestamp("review_date"));
        review.setVendorResponse(rs.getString("vendor_response"));
        review.setResponseDate(rs.getTimestamp("response_date"));
        review.setCustomerName(rs.getString("customer_name"));
        review.setProductName(rs.getString("product_name"));
        return review;
    }

    private List<Review> query(String sql, int param) {
        List<Review> reviews = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (param > 0) {
                ps.setInt(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reviews.add(map(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reviews;
    }

    public boolean addReview(Review review) {
        String sql = "INSERT INTO reviews (customer_id, product_id, rating, comment) "
                   + "VALUES (?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, review.getCustomerId());
            ps.setInt(2, review.getProductId());
            ps.setInt(3, review.getRating());
            ps.setString(4, review.getComment());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean exists(int customerId, int productId) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT 1 FROM reviews WHERE customer_id = ? AND product_id = ?")) {
            ps.setInt(1, customerId);
            ps.setInt(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return true;
        }
    }

    public List<Review> getByProduct(int productId) {
        return query(BASE_SELECT + "WHERE r.product_id = ? ORDER BY r.id DESC", productId);
    }

    public List<Review> getByCustomer(int customerId) {
        return query(BASE_SELECT + "WHERE r.customer_id = ? ORDER BY r.id DESC", customerId);
    }

    public List<Review> getByVendor(int vendorId) {
        return query(BASE_SELECT + "WHERE p.vendor_id = ? ORDER BY "
                   + "(r.vendor_response IS NULL) DESC, r.id DESC", vendorId);
    }

    public List<Review> getAll() {
        return query(BASE_SELECT + "ORDER BY r.id DESC", 0);
    }

    public List<Review> getRecent(int limit) {
        return query(BASE_SELECT + "ORDER BY r.id DESC LIMIT " + Math.max(1, limit), 0);
    }

    /** Saves the vendor's reply, only if the review belongs to one of his products. */
    public boolean respond(int reviewId, int vendorId, String response) {
        String sql = "UPDATE reviews r JOIN products p ON r.product_id = p.id "
                   + "SET r.vendor_response = ?, r.response_date = NOW() "
                   + "WHERE r.id = ? AND p.vendor_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, response);
            ps.setInt(2, reviewId);
            ps.setInt(3, vendorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int reviewId) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM reviews WHERE id = ?")) {
            ps.setInt(1, reviewId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int countAll() {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM reviews");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }
}
