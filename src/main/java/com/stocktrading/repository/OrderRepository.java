package com.stocktrading.repository;

import com.stocktrading.models.Order;

import java.util.List;
import java.util.UUID;

public interface OrderRepository {
    Order save(Order order);

    List<Order> findByUserId(UUID userId);

    void persist();
}
