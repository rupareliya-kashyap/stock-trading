package services;

import models.User;

import java.util.ArrayList;
import java.util.List;

public class UserService {
    private final List<User> users = new ArrayList<>();



    public List<User> getUsers() {
        return users;
    }
}
