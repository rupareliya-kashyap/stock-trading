package com.stocktrading.services;

import com.stocktrading.models.Stock;
import com.stocktrading.models.User;
import com.stocktrading.session.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class UserService {
    private final SessionManager sessionManager;
    private final List<User> users = new ArrayList<>();

    public UserService() {
        this.sessionManager = SessionManager.getInstance();
    }

    public String login(String username, String password) {
        if (sessionManager.isLoggedIn()) {
            throw new IllegalArgumentException("User already logged in");
        }

        for (User user : users) {
            if (user.getUsername().equals(username))
                throw new IllegalArgumentException("Username already exists");
        }

        User user = new User(username, password);
        users.add(user);
        sessionManager.login(user);

        return "Successfully logged in!";
    }

    public List<Stock> viewPortfolio() {
        if (!sessionManager.isLoggedIn()) {
            throw new IllegalStateException("Please log in first.");
        }

        return sessionManager.getCurrentUser().getPortfolio();
    }

    public List<User> getUsers() {
        return users;
    }
}
