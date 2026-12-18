package com.demo.exceptions;

public class GroceryException extends Exception {
    private static final long serialVersionUID = 1L;

    public GroceryException(String message) {
        super(message);
    }

    public GroceryException(String message, Throwable cause) {
        super(message, cause);
    }
}
