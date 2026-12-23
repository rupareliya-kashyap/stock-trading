package com.stocktrading.services;

import com.stocktrading.exceptions.UserAlreadyExistsException;
import com.stocktrading.models.User;
import com.stocktrading.repository.UserRepository;
import com.stocktrading.session.SessionManager;

import java.util.Optional;

public class AuthService {
    private final SessionManager sessionManager;
    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.sessionManager = SessionManager.getInstance();
        this.userRepository = userRepository;
    }

    public String register(String username, String password) {
        if (username == null || password == null)
            throw new IllegalArgumentException("username & password cannot be null");
        if (sessionManager.isLoggedIn()) {
            throw new IllegalArgumentException("User already logged in");
        }

        if (userRepository.findByUsername(username).isPresent()) {
            throw new UserAlreadyExistsException("User with username " + username + " already exists");
        }

        User user = new User(username, password);
        userRepository.save(user);

        return "Successfully Registered in!";
    }

    public String login(String username, String password) {
        if (username == null || password == null)
            throw new IllegalArgumentException("username & password cannot be null");
        if (sessionManager.isLoggedIn()) {
            throw new IllegalArgumentException("User already logged in");
        }

        Optional<User> user = userRepository.login(username, password);

        if (user.isEmpty())
            throw new IllegalArgumentException("Incorrect username or password");

        sessionManager.login(user.get());
        return "Successfully logged in";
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
}
