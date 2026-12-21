package com.stocktrading.services;

import com.stocktrading.models.StockEntry;
import com.stocktrading.models.User;
import com.stocktrading.session.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class AuthService {
    private final SessionManager sessionManager;
    private final List<User> users = new ArrayList<>();

    public AuthService() {
        this.sessionManager = SessionManager.getInstance();
        users.add(new User("kashyap", "12345"));
    }

    public String register(String username, String password) {
        if (sessionManager.isLoggedIn()) {
            throw new IllegalArgumentException("User already logged in");
        }

        for (User user : users) {
            if (user.getUsername().equals(username))
                throw new IllegalArgumentException("Username already exists");
        }

        User user = new User(username, password);
        users.add(user);

        return "Successfully Registered in!";
    }

    public String login(String username, String password) {
        if (sessionManager.isLoggedIn()) {
            throw new IllegalArgumentException("User already logged in");
        }

        for (User user : users) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                sessionManager.login(user);
                return "Successfully logged in!";
            }
        }

        return "Incorrect username or password";
    }

    public String logout() {
        if (sessionManager.isLoggedIn()) {
            sessionManager.logout();
            return "Successfully logged out!";
        }

        throw new IllegalCallerException("User is not logged in");
    }

    public boolean isLoggedIn() {
        return sessionManager.isLoggedIn();
    }

    public List<User> getUsers() {
        return users;
    }
}
