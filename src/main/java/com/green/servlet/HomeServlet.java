package com.green.servlet;

import com.green.dao.ProductDAO;
import com.green.dao.WishlistDAO;
import com.green.util.Web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Home page: hero section, categories and the newest approved products. */
@WebServlet("/home")
public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        ProductDAO productDAO = new ProductDAO();
        request.setAttribute("featured", productDAO.getLatestApproved(6));
        request.setAttribute("categories", productDAO.getCategories());
        if ("customer".equals(Web.role(request))) {
            request.setAttribute("wishlistIds",
                    new WishlistDAO().getProductIds(Web.userId(request)));
        }
        Web.forward(request, response, "home");
    }
}
