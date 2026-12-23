package com.stocktrading.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record Order(UUID orderId, OrderType orderType, Stock stock, BigDecimal price, int quantity, LocalDateTime orderDate) {

    public Order(OrderType orderType, Stock stock, BigDecimal price, int quantity) {
        this(UUID.randomUUID(), orderType, stock, price, quantity, LocalDateTime.now());
    }
}
