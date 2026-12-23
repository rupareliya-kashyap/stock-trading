package com.stocktrading.repository.storage;

import com.stocktrading.models.User;

import java.util.Collection;
import java.util.List;

public interface UserStorage {
    List<User> loadAll();

    void saveAll(Collection<User> users);
}
