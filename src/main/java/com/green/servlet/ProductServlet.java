package com.green.servlet;

import com.green.dao.OrderDAO;
import com.green.dao.ProductDAO;
import com.green.dao.ReviewDAO;
import com.green.dao.WishlistDAO;
import com.green.model.Product;
import com.green.util.Web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Public product pages:
 *   /products  - browse with search, category filter and sorting
 *   /product   - one product with its reviews
 */
@WebServlet({"/products", "/product"})
public class ProductServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if ("/product".equals(request.getServletPath())) {
            showProduct(request, response);
        } else {
            listProducts(request, response);
        }
    }

    private void listProducts(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String q = Web.param(request, "q");
        String category = Web.param(request, "category");
        String sort = Web.param(request, "sort");

        ProductDAO productDAO = new ProductDAO();
        request.setAttribute("products", productDAO.search(q, category, sort));
        request.setAttribute("categories", productDAO.getCategories());
        request.setAttribute("q", q);
        request.setAttribute("category", category);
        request.setAttribute("sort", sort);

        if ("customer".equals(Web.role(request))) {
            request.setAttribute("wishlistIds",
                    new WishlistDAO().getProductIds(Web.userId(request)));
        }
        Web.forward(request, response, "products");
    }

    private void showProduct(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Product product = new ProductDAO().getById(Web.intParam(request, "id", 0));
        String role = Web.role(request);
        int userId = Web.userId(request);

        // unapproved products are visible only to their vendor and to the admin
        boolean allowed = product != null && ("approved".equals(product.getStatus())
                || "admin".equals(role)
                || ("vendor".equals(role) && product.getVendorId() == userId));
        if (!allowed) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Product not found.");
            return;
        }

        request.setAttribute("product", product);
        request.setAttribute("reviews", new ReviewDAO().getByProduct(product.getId()));

        if ("customer".equals(role)) {
            boolean purchased = new OrderDAO().hasPurchased(userId, product.getId());
            boolean reviewed = new ReviewDAO().exists(userId, product.getId());
            request.setAttribute("canReview", purchased && !reviewed);
            request.setAttribute("inWishlist",
                    new WishlistDAO().getProductIds(userId).contains(product.getId()));
        }
        Web.forward(request, response, "product-detail");
    }
}
