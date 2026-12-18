package com.demo.util;

public final class PasswordUtil {

    private PasswordUtil() {
    }

    // Returns the password unchanged.
    // Method name is retained to avoid changing other classes.
    public static String hash(String password) {
        return password;
    }

    // Compares the entered password with the stored password.
    public static boolean verify(String password, String stored) {
        if (password == null || stored == null) {
            return false;
        }

        return password.equals(stored);
    }
}