package com.demo.dao;

import com.demo.model.Product;

import java.sql.SQLException;
import java.util.List;

public interface ProductDao {
    List<Product> findAll(String search) throws SQLException;

    Product findById(int id) throws SQLException;

    void create(Product p) throws SQLException;

    boolean update(Product p) throws SQLException;

    boolean delete(int id) throws SQLException;
}
