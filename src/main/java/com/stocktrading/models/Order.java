package com.stocktrading.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Order {
    private UUID orderId;
    private OrderType orderType;
    private String stockSymbol;
    private BigDecimal stockPrice;
    private UUID userId;
    private int quantity;
    private LocalDateTime orderDate;

    public Order(OrderType orderType, String stockSymbol, BigDecimal stockPrice, UUID userId, int quantity) {
        this.orderId = UUID.randomUUID();
        this.orderType = orderType;
        this.stockSymbol = stockSymbol;
        this.stockPrice = stockPrice;
        this.userId = userId;
        this.quantity = quantity;
        this.orderDate = LocalDateTime.now();
    }
}
