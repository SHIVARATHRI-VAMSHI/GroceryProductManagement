package com.demo.exceptions;

public class ProductNotFoundException extends GroceryException {
    private static final long serialVersionUID = 1L;

    public ProductNotFoundException() {
        super("Product not found. It may have been deleted.");
    }
}
