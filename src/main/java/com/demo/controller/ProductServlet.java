package com.demo.controller;

import com.demo.exceptions.GroceryException;
import com.demo.exceptions.ProductNotFoundException;
import com.demo.model.Product;
import com.demo.service.ProductService;
import com.demo.service.ProductServiceImpl;
import com.demo.service.UserService;
import com.demo.service.UserServiceImpl;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/products/*")
public class ProductServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final ProductService service = new ProductServiceImpl();
    private final UserService userService = new UserServiceImpl();

    private boolean isAdmin(HttpServletRequest request) {
        return "ADMIN".equals(request.getSession(false).getAttribute("role"));
    }

    private int productId(HttpServletRequest request) {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException e) {
            // Return the same validation message for absent and malformed IDs.
        }
        throw new IllegalArgumentException("Invalid product ID.");
    }

    private void view(HttpServletRequest request, HttpServletResponse response, String page)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.getRequestDispatcher("/WEB-INF/views/" + page + ".jsp").forward(request, response);
    }

    private void error(
            HttpServletRequest request, HttpServletResponse response, int status, String message)
            throws ServletException, IOException {
        response.setStatus(status);
        request.setAttribute("error", message);
        view(request, response, "error");
    }

    private void summary(HttpServletRequest request, List<Product> products) {
        long units = 0;
        long expired = 0;
        long lowStock = 0;
        BigDecimal value = BigDecimal.ZERO;
        for (Product product : products) {
            units += product.getQuantity();
            value = value.add(product.getStockValue());
            if (product.isExpired()) {
                expired++;
            }
            if (product.getQuantity() <= 5) {
                lowStock++;
            }
        }
        request.setAttribute("total", products.size());
        request.setAttribute("units", units);
        request.setAttribute("expired", expired);
        request.setAttribute("lowStock", lowStock);
        request.setAttribute("stockValue", value);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        if (action == null || "/".equals(action)) {
            action = "/dashboard";
        }
        request.setAttribute("activePage", action);
        request.setAttribute("success", request.getSession(false).getAttribute("flash"));
        request.getSession(false).removeAttribute("flash");
        try {
            switch (action) {
                case "/dashboard":
                    summary(request, service.getAllProducts(""));
                    if (isAdmin(request)) {
                        request.setAttribute("totalUsers", userService.getAllUsers().size());
                    }
                    view(request, response, "dashboard");
                    break;
                case "/list":
                    List<Product> products = service.getAllProducts(request.getParameter("q"));
                    request.setAttribute("products", products);
                    summary(request, products);
                    view(request, response, "product-list");
                    break;
                case "/new":
                case "/edit":
                    if (!isAdmin(request)) {
                        error(request, response, 403, "Only administrators can manage products.");
                        return;
                    }
                    boolean edit = "/edit".equals(action);
                    request.setAttribute("edit", edit);
                    if (edit) {
                        request.setAttribute("product", service.getProductById(productId(request)));
                    }
                    view(request, response, "product-form");
                    break;
                case "/users":
                    if (!isAdmin(request)) {
                        error(
                                request,
                                response,
                                403,
                                "Only administrators can view registered users.");
                        return;
                    }
                    request.setAttribute("users", userService.getAllUsers());
                    view(request, response, "user-list");
                    break;
                case "/profile":
                    request.setAttribute(
                            "user",
                            userService.getUserById(
                                    (Integer) request.getSession(false).getAttribute("userId")));
                    view(request, response, "profile");
                    break;
                default:
                    error(request, response, 404, "Page not found.");
            }
        } catch (ProductNotFoundException e) {
            error(request, response, 404, e.getMessage());
        } catch (IllegalArgumentException e) {
            error(request, response, 400, e.getMessage());
        } catch (GroceryException e) {
            log("Product request failed", e);
            error(request, response, 503, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request)) {
            error(request, response, 403, "Only administrators can manage products.");
            return;
        }
        String action = request.getPathInfo();
        boolean edit = "/update".equals(action);
        if (!edit && !"/create".equals(action) && !"/delete".equals(action)) {
            error(request, response, 404, "Page not found.");
            return;
        }
        try {
            if ("/delete".equals(action)) {
                service.deleteProduct(productId(request));
                request.getSession(false).setAttribute("flash", "Product deleted successfully.");
            } else {
                Product product =
                        ProductServiceImpl.parse(
                                request.getParameter("name"),
                                request.getParameter("category"),
                                request.getParameter("price"),
                                request.getParameter("quantity"),
                                request.getParameter("expiryDate"));
                if (edit) {
                    product.setId(productId(request));
                    service.updateProduct(product);
                } else {
                    service.createProduct(product);
                }
                request.getSession(false)
                        .setAttribute(
                                "flash",
                                edit
                                        ? "Product updated successfully."
                                        : "Product added successfully.");
            }
            response.sendRedirect(request.getContextPath() + "/products/list");
        } catch (ProductNotFoundException e) {
            error(request, response, 404, e.getMessage());
        } catch (IllegalArgumentException e) {
            if ("/delete".equals(action)) {
                error(request, response, 400, e.getMessage());
                return;
            }
            response.setStatus(400);
            request.setAttribute("error", e.getMessage());
            request.setAttribute("edit", edit);
            request.setAttribute("submitted", true);
            request.setAttribute("activePage", edit ? "/edit" : "/new");
            view(request, response, "product-form");
        } catch (GroceryException e) {
            log("Product operation failed", e);
            error(request, response, 503, e.getMessage());
        }
    }
}
