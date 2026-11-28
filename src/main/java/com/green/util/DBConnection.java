package com.green.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens JDBC connections. Settings come from db.properties and can be
 * overridden with the DB_URL, DB_USER and DB_PASSWORD environment variables.
 * Callers must close the returned connection (use try-with-resources).
 */
public class DBConnection {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = DBConnection.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String setting(String envName, String propName, String defaultValue) {
        String value = System.getenv(envName);
        if (value != null && !value.isEmpty()) {
            return value;
        }
        return PROPS.getProperty(propName, defaultValue);
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found", e);
        }
        return DriverManager.getConnection(
                setting("DB_URL", "db.url",
                        "jdbc:mysql://localhost:3306/green_technology_marketplace"),
                setting("DB_USER", "db.user", "root"),
                setting("DB_PASSWORD", "db.password", ""));
    }

    /** Quick manual test: run this class to check the database connection. */
    public static void main(String[] args) {
        try (Connection c = getConnection()) {
            System.out.println("Database connected successfully: " + c.getMetaData().getURL());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
