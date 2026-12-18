package com.demo.service;

import com.demo.exceptions.GroceryException;
import com.demo.model.User;

import java.util.List;

public interface UserService {
    void register(User user, String password) throws GroceryException;

    User login(String email, String password) throws GroceryException;

    User getUserById(int id) throws GroceryException;

    List<User> getAllUsers() throws GroceryException;
}
