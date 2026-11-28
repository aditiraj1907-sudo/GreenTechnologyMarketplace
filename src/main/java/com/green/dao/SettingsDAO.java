package com.green.dao;

import com.green.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** System-wide settings stored in the settings table, cached for 60 seconds. */
public class SettingsDAO {

    private static final long CACHE_MILLIS = 60_000;
    private static volatile Map<String, String> cache;
    private static volatile long loadedAt;

    public static Map<String, String> defaults() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("site_name", "Green Technology Marketplace");
        map.put("tagline", "Shop Smart. Live Green. Build a Better Future.");
        map.put("support_email", "support@greenmarketplace.com");
        map.put("currency_symbol", "₹");
        map.put("allow_registration", "true");
        map.put("auto_approve_products", "false");
        return map;
    }

    public static Map<String, String> getCached() {
        if (cache == null || System.currentTimeMillis() - loadedAt > CACHE_MILLIS) {
            reload();
        }
        return cache;
    }

    public static synchronized void reload() {
        Map<String, String> map = defaults();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT setting_name, setting_value FROM settings");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String value = rs.getString("setting_value");
                if (value != null) {
                    map.put(rs.getString("setting_name"), value);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        cache = Collections.unmodifiableMap(map);
        loadedAt = System.currentTimeMillis();
    }

    public static boolean isTrue(String key) {
        return "true".equalsIgnoreCase(getCached().get(key));
    }

    public static boolean save(Map<String, String> values) {
        String sql = "INSERT INTO settings (setting_name, setting_value) VALUES (?, ?) "
                   + "ON DUPLICATE KEY UPDATE setting_value = VALUES(setting_value)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (Map.Entry<String, String> entry : values.entrySet()) {
                ps.setString(1, entry.getKey());
                ps.setString(2, entry.getValue());
                ps.addBatch();
            }
            ps.executeBatch();
            reload();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
