package com.stocktrading.session;

import com.stocktrading.models.User;

public class SessionManager {

    private User currentUser;

    private SessionManager() {}

    private static final class InstanceHolder {
        public static final SessionManager instance = new SessionManager();
    }

    public static SessionManager getInstance() {
        return InstanceHolder.instance;
    }

    public void login(User user) {
        if (user == null)
            throw new IllegalArgumentException("User cannot be null");
        this.currentUser = user;
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}
