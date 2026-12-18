package com.demo.exceptions;

public class DuplicateEmailException extends GroceryException {
    private static final long serialVersionUID = 1L;

    public DuplicateEmailException(String message) {
        super(message);
    }
}
