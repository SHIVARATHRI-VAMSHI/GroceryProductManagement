package com.demo.service;

import com.demo.dao.ProductDao;
import com.demo.dao.ProductDaoImpl;
import com.demo.exceptions.GroceryException;
import com.demo.exceptions.ProductNotFoundException;
import com.demo.model.Product;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ProductServiceImpl implements ProductService {
    private final ProductDao dao = new ProductDaoImpl();

    @Override
    public List<Product> getAllProducts(String search) throws GroceryException {
        try {
            return dao.findAll(search == null ? "" : search.trim());
        } catch (SQLException e) {
            throw new GroceryException(
                    "Unable to load products. Check the database connection.", e);
        }
    }

    @Override
    public Product getProductById(int id) throws GroceryException {
        try {
            Product product = dao.findById(id);
            if (product == null) {
                throw new ProductNotFoundException();
            }
            return product;
        } catch (SQLException e) {
            throw new GroceryException("Unable to load product.", e);
        }
    }

    @Override
    public void createProduct(Product product) throws GroceryException {
        validate(product);
        try {
            dao.create(product);
        } catch (SQLException e) {
            throw new GroceryException("Unable to create product.", e);
        }
    }

    @Override
    public void updateProduct(Product product) throws GroceryException {
        validate(product);
        try {
            if (!dao.update(product)) {
                throw new ProductNotFoundException();
            }
        } catch (SQLException e) {
            throw new GroceryException("Unable to update product.", e);
        }
    }

    @Override
    public void deleteProduct(int id) throws GroceryException {
        try {
            if (!dao.delete(id)) {
                throw new ProductNotFoundException();
            }
        } catch (SQLException e) {
            throw new GroceryException("Unable to delete product.", e);
        }
    }

    public static Product parse(
            String name, String category, String price, String quantity, String date) {
        Product p = new Product();
        p.setName(name);
        p.setCategory(category);
        try {
            p.setPrice(new BigDecimal(price == null ? "" : price.trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid price.");
        }
        try {
            p.setQuantity(Integer.parseInt(quantity == null ? "" : quantity.trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Quantity must be a whole number from 0 to 1,000,000.");
        }
        try {
            p.setExpiryDate(LocalDate.parse(date == null ? "" : date));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Enter a valid expiry date.");
        }
        validate(p);
        return p;
    }

    public static void validate(Product p) {
        if (p.getName() == null
                || p.getName().trim().isEmpty()
                || p.getName().trim().length() > 100)
            throw new IllegalArgumentException(
                    "Product name is required (maximum 100 characters).");
        if (p.getCategory() == null
                || p.getCategory().trim().isEmpty()
                || p.getCategory().trim().length() > 60)
            throw new IllegalArgumentException("Category is required (maximum 60 characters).");
        if (p.getPrice() == null
                || p.getPrice().signum() < 0
                || p.getPrice().compareTo(new BigDecimal("99999999.99")) > 0
                || p.getPrice().stripTrailingZeros().scale() > 2)
            throw new IllegalArgumentException(
                    "Price must be from 0 to 99,999,999.99 with at most two decimal places.");
        if (p.getQuantity() < 0 || p.getQuantity() > 1000000)
            throw new IllegalArgumentException("Quantity must be from 0 to 1,000,000.");
        if (p.getExpiryDate() == null
                || p.getExpiryDate().getYear() < 1000
                || p.getExpiryDate().getYear() > 9999)
            throw new IllegalArgumentException("Expiry year must be between 1000 and 9999.");
        p.setName(p.getName().trim());
        p.setCategory(p.getCategory().trim());
    }
}
