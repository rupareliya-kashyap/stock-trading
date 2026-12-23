package com.stocktrading.repository.impl;

import com.stocktrading.models.Order;
import com.stocktrading.repository.OrderRepository;
import com.stocktrading.repository.storage.OrderStorage;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class InMemoryOrderRepository implements OrderRepository {
    private final List<Order> orders = new ArrayList<>();
    private final OrderStorage orderStorage;

    public InMemoryOrderRepository(OrderStorage orderStorage) {
        this.orderStorage = orderStorage;
        if (this.orderStorage != null) {
            orders.addAll(this.orderStorage.loadAll());
        }
    }

    @Override
    public Order save(Order order) {
        orders.add(order);
        return order;
    }

    @Override
    public List<Order> findByUserId(UUID userId) {
        return orders.stream()
                .filter(order -> order.userId().equals(userId))
                .toList();
    }

    @Override
    public void persist() {
        if (orderStorage != null) {
            orderStorage.saveAll(orders);
        }
    }
}
