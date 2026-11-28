package com.green.util;

import com.green.dao.SettingsDAO;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Runs for every request:
 *  - sets UTF-8 encoding
 *  - creates the CSRF token and checks it on every POST
 *  - moves the one-time flash message from the session to the request
 *  - exposes the system settings to the JSPs
 *  - protects /admin/*, /vendor/* and /customer/* by login and role
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        request.setCharacterEncoding("UTF-8");

        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/images/")) {
            chain.doFilter(req, res);
            return;
        }

        HttpSession session = request.getSession();

        String csrf = (String) session.getAttribute("csrfToken");
        if (csrf == null) {
            byte[] bytes = new byte[24];
            RANDOM.nextBytes(bytes);
            csrf = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute("csrfToken", csrf);
        }

        Object flashMsg = session.getAttribute("flashMsg");
        if (flashMsg != null) {
            request.setAttribute("flashMsg", flashMsg);
            request.setAttribute("flashType", session.getAttribute("flashType"));
            session.removeAttribute("flashMsg");
            session.removeAttribute("flashType");
        }

        request.setAttribute("settings", SettingsDAO.getCached());

        if ("POST".equalsIgnoreCase(request.getMethod())) {
            String sent = request.getParameter("_csrf");
            if (sent == null || !MessageDigest.isEqual(
                    sent.getBytes(StandardCharsets.UTF_8), csrf.getBytes(StandardCharsets.UTF_8))) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "Your session security token is missing or expired. "
                        + "Please go back, refresh the page and try again.");
                return;
            }
        }

        String required = null;
        if (path.equals("/admin") || path.startsWith("/admin/")) {
            required = "admin";
        } else if (path.equals("/vendor") || path.startsWith("/vendor/")) {
            required = "vendor";
        } else if (path.equals("/customer") || path.startsWith("/customer/")) {
            required = "customer";
        }

        if (required != null) {
            String role = (String) session.getAttribute("userRole");
            if (role == null) {
                Web.flash(request, "error", "Please log in to continue.");
                Web.redirect(request, response, "/login");
                return;
            }
            if (!required.equals(role)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "You do not have permission to open this page.");
                return;
            }
        }

        chain.doFilter(req, res);
    }
}
