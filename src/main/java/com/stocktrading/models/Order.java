package com.stocktrading.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record Order(UUID orderId, UUID userId, OrderType orderType, Stock stock, BigDecimal price, int quantity, LocalDateTime orderDate) {

    public Order(UUID userId, OrderType orderType, Stock stock, BigDecimal price, int quantity) {
        this(UUID.randomUUID(), userId, orderType, stock, price, quantity, LocalDateTime.now());
    }
}
