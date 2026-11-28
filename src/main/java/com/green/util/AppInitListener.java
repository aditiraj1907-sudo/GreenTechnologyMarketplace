package com.green.util;

import com.green.dao.SettingsDAO;
import com.green.dao.UserDAO;
import com.green.model.User;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/** Runs once when the application starts: loads settings and creates the first admin. */
@WebListener
public class AppInitListener implements ServletContextListener {

    public static final String DEFAULT_ADMIN_EMAIL = "admin@green.com";
    public static final String DEFAULT_ADMIN_PASSWORD = "Admin@123";

    @Override
    public void contextInitialized(ServletContextEvent event) {
        try {
            SettingsDAO.reload();

            UserDAO userDAO = new UserDAO();
            if (!userDAO.hasAdmin()) {
                User admin = new User();
                admin.setName("Administrator");
                admin.setEmail(DEFAULT_ADMIN_EMAIL);
                admin.setPassword(PasswordUtil.hash(DEFAULT_ADMIN_PASSWORD));
                admin.setRole("admin");
                if (userDAO.addUser(admin)) {
                    event.getServletContext().log("Default admin created: "
                            + DEFAULT_ADMIN_EMAIL + " - change the password after first login!");
                }
            }
        } catch (RuntimeException e) {
            event.getServletContext().log("Startup check failed (is MySQL running?)", e);
        }
    }
}
