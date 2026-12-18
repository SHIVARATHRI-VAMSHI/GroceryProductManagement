package com.demo.service;

import com.demo.exceptions.GroceryException;
import com.demo.model.Product;

import java.util.List;

public interface ProductService {
    List<Product> getAllProducts(String search) throws GroceryException;

    Product getProductById(int id) throws GroceryException;

    void createProduct(Product product) throws GroceryException;

    void updateProduct(Product product) throws GroceryException;

    void deleteProduct(int id) throws GroceryException;
}
