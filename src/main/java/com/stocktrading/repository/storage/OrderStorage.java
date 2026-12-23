package com.stocktrading.repository.storage;

import com.stocktrading.models.Order;

import java.util.Collection;
import java.util.List;

public interface OrderStorage {
    List<Order> loadAll();

    void saveAll(Collection<Order> orders);
}
