package com.green.util;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.regex.Pattern;

/** Small helpers shared by all servlets. */
public final class Web {

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Web() {
    }

    // ---------- request parameters ----------

    public static String param(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }

    public static int intParam(HttpServletRequest request, String name, int defaultValue) {
        try {
            return Integer.parseInt(param(request, name));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static double doubleParam(HttpServletRequest request, String name, double defaultValue) {
        try {
            return Double.parseDouble(param(request, name));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static boolean isEmail(String value) {
        return value != null && value.length() <= 100 && EMAIL.matcher(value).matches();
    }

    /** The part of the URL after the servlet mapping, e.g. "/orders" for /customer/orders. */
    public static String subPath(HttpServletRequest request) {
        String path = request.getPathInfo();
        if (path == null || path.isEmpty()) {
            return "/";
        }
        if (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        return path;
    }

    // ---------- session ----------

    public static int userId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return 0;
        }
        Object id = session.getAttribute("userId");
        return id instanceof Integer ? (Integer) id : 0;
    }

    public static String role(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        return (String) session.getAttribute("userRole");
    }

    public static String dashboardPath(String role) {
        if ("admin".equals(role)) {
            return "/admin/dashboard";
        }
        if ("vendor".equals(role)) {
            return "/vendor/dashboard";
        }
        return "/customer/dashboard";
    }

    // ---------- messages, navigation ----------

    /** Stores a one-time message (type: success, error or info) shown on the next page. */
    public static void flash(HttpServletRequest request, String type, String message) {
        HttpSession session = request.getSession();
        session.setAttribute("flashType", type);
        session.setAttribute("flashMsg", message);
    }

    public static void forward(HttpServletRequest request, HttpServletResponse response,
                               String view) throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(request, response);
    }

    public static void redirect(HttpServletRequest request, HttpServletResponse response,
                                String path) throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }

    /** Only allows redirects to a path inside this application. */
    public static String safePath(String path, String fallback) {
        if (path != null && path.startsWith("/") && !path.startsWith("//")
                && !path.contains("\\") && !path.contains("\r") && !path.contains("\n")) {
            return path;
        }
        return fallback;
    }
}
