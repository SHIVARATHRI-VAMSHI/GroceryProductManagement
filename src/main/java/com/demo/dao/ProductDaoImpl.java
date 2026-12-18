package com.demo.dao;

import com.demo.model.Product;
import com.demo.util.DBConnection;

import java.sql.*;
import java.util.*;

public class ProductDaoImpl implements ProductDao {
    private Product map(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setCategory(rs.getString("category"));
        p.setPrice(rs.getBigDecimal("price"));
        p.setQuantity(rs.getInt("quantity"));
        p.setExpiryDate(rs.getDate("expiry_date").toLocalDate());
        return p;
    }

    public List<Product> findAll(String search) throws SQLException {
        String sql =
                "SELECT * FROM products WHERE LOCATE(LOWER(?),LOWER(name))>0 OR"
                    + " LOCATE(LOWER(?),LOWER(category))>0 ORDER BY id DESC";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, search);
            ps.setString(2, search);
            try (ResultSet rs = ps.executeQuery()) {
                List<Product> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    public Product findById(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT * FROM products WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    private void bind(PreparedStatement ps, Product p) throws SQLException {
        ps.setString(1, p.getName());
        ps.setString(2, p.getCategory());
        ps.setBigDecimal(3, p.getPrice());
        ps.setInt(4, p.getQuantity());
        ps.setDate(5, java.sql.Date.valueOf(p.getExpiryDate()));
    }

    public void create(Product p) throws SQLException {
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps =
                        c.prepareStatement(
                                "INSERT INTO products(name,category,price,quantity,expiry_date)"
                                        + " VALUES(?,?,?,?,?)",
                                Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, p);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) p.setId(rs.getInt(1));
            }
        }
    }

    public boolean update(Product p) throws SQLException {
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps =
                        c.prepareStatement(
                                "UPDATE products SET"
                                    + " name=?,category=?,price=?,quantity=?,expiry_date=? WHERE"
                                    + " id=?")) {
            bind(ps, p);
            ps.setInt(6, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("DELETE FROM products WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
