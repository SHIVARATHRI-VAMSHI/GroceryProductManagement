package com.demo.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Database configuration is kept here, matching the supplied Eclipse template. */
public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/grocery_db";
    private static final String USER = "root";
    private static final String PASSWORD = "Vamshi@2211";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private static String setting(String environmentName, String fallback) {
        String value = System.getenv(environmentName);
        return value == null ? fallback : value;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                setting("GROCERY_DB_URL", URL),
                setting("GROCERY_DB_USER", USER),
                setting("GROCERY_DB_PASSWORD", PASSWORD));
    }
}
