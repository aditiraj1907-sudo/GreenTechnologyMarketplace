package com.green.dao;

import com.green.model.Product;
import com.green.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProductDAO {

    /** Base query: product + vendor name + average rating + number of reviews. */
    static final String BASE_SELECT =
            "SELECT p.*, u.name AS vendor_name, "
          + "(SELECT COALESCE(AVG(r.rating), 0) FROM reviews r WHERE r.product_id = p.id) AS avg_rating, "
          + "(SELECT COUNT(*) FROM reviews r WHERE r.product_id = p.id) AS review_count "
          + "FROM products p JOIN users u ON p.vendor_id = u.id ";

    static Product map(ResultSet rs) throws SQLException {
        Product product = new Product(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getDouble("price"),
                rs.getString("category"),
                rs.getInt("vendor_id"),
                rs.getString("status"));
        product.setStock(rs.getInt("stock"));
        product.setCreatedAt(rs.getTimestamp("created_at"));
        product.setVendorName(rs.getString("vendor_name"));
        product.setAvgRating(rs.getDouble("avg_rating"));
        product.setReviewCount(rs.getInt("review_count"));
        return product;
    }

    private List<Product> query(String sql, List<Object> params) {
        List<Product> products = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(map(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    // ---------- customer side ----------

    /** Approved products, optionally filtered by search text and category. */
    public List<Product> search(String text, String category, String sort) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE p.status = 'approved' ");
        List<Object> params = new ArrayList<>();
        if (text != null && !text.isEmpty()) {
            sql.append("AND (p.name LIKE ? OR p.description LIKE ? OR p.category LIKE ?) ");
            String like = "%" + text + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (category != null && !category.isEmpty()) {
            sql.append("AND p.category = ? ");
            params.add(category);
        }
        if ("price_asc".equals(sort)) {
            sql.append("ORDER BY p.price ASC");
        } else if ("price_desc".equals(sort)) {
            sql.append("ORDER BY p.price DESC");
        } else if ("rating".equals(sort)) {
            sql.append("ORDER BY avg_rating DESC, review_count DESC");
        } else {
            sql.append("ORDER BY p.id DESC");
        }
        return query(sql.toString(), params);
    }

    public List<Product> getAllProducts() {
        return search(null, null, null);
    }

    public List<Product> getLatestApproved(int limit) {
        List<Object> params = new ArrayList<>();
        params.add(limit);
        return query(BASE_SELECT + "WHERE p.status = 'approved' ORDER BY p.id DESC LIMIT ?", params);
    }

    public List<String> getCategories() {
        List<String> categories = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT DISTINCT category FROM products WHERE status = 'approved' "
                   + "AND category IS NOT NULL AND category <> '' ORDER BY category");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                categories.add(rs.getString(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return categories;
    }

    public Product getById(int id) {
        List<Object> params = new ArrayList<>();
        params.add(id);
        List<Product> list = query(BASE_SELECT + "WHERE p.id = ?", params);
        return list.isEmpty() ? null : list.get(0);
    }

    // ---------- vendor side ----------

    public List<Product> getByVendor(int vendorId) {
        List<Object> params = new ArrayList<>();
        params.add(vendorId);
        return query(BASE_SELECT + "WHERE p.vendor_id = ? ORDER BY p.id DESC", params);
    }

    public boolean addProduct(Product product) {
        String sql = "INSERT INTO products "
                   + "(name, description, price, category, vendor_id, stock, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, product.getName());
            ps.setString(2, product.getDescription());
            ps.setDouble(3, product.getPrice());
            ps.setString(4, product.getCategory());
            ps.setInt(5, product.getVendorId());
            ps.setInt(6, product.getStock());
            ps.setString(7, product.getStatus());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Updates a product only if it belongs to the given vendor. */
    public boolean updateProduct(Product product) {
        String sql = "UPDATE products SET name = ?, description = ?, price = ?, category = ?, "
                   + "stock = ?, status = ? WHERE id = ? AND vendor_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, product.getName());
            ps.setString(2, product.getDescription());
            ps.setDouble(3, product.getPrice());
            ps.setString(4, product.getCategory());
            ps.setInt(5, product.getStock());
            ps.setString(6, product.getStatus());
            ps.setInt(7, product.getId());
            ps.setInt(8, product.getVendorId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Returns false if the product has orders (it can then not be deleted). */
    public boolean deleteProduct(int id, int vendorId) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM products WHERE id = ? AND vendor_id = ?")) {
            ps.setInt(1, id);
            ps.setInt(2, vendorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    // ---------- admin side ----------

    /** All products; status may be empty for "all". */
    public List<Product> getAll(String status) {
        List<Object> params = new ArrayList<>();
        String sql = BASE_SELECT;
        if (status != null && !status.isEmpty()) {
            sql += "WHERE p.status = ? ";
            params.add(status);
        }
        return query(sql + "ORDER BY FIELD(p.status, 'pending', 'approved', 'rejected'), p.id DESC",
                params);
    }

    public boolean updateStatus(int id, String status) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE products SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Map<String, Integer> countByStatus() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("approved", 0);
        counts.put("pending", 0);
        counts.put("rejected", 0);
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT status, COUNT(*) AS n FROM products GROUP BY status");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                counts.put(rs.getString("status"), rs.getInt("n"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return counts;
    }
}
