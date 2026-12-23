package com.stocktrading.services;

import com.stocktrading.models.Order;
import com.stocktrading.repository.OrderRepository;

import java.util.List;
import java.util.UUID;

public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Order recordOrder(Order order) {
        return orderRepository.save(order);
    }

    public List<Order> getOrdersByUserId(UUID userId) {
        return orderRepository.findByUserId(userId);
    }

    public void persist() {
        orderRepository.persist();
    }
}
