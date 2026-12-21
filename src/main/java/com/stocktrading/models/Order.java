package com.stocktrading.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Order {
    private UUID orderId;
    private OrderType orderType;
    private StockEntry stockEntry;
    private User user;
    private Transaction transaction;
    private LocalDateTime orderDate;

    public Order(OrderType orderType, StockEntry stockEntry, User user, Transaction transaction) {
        this.orderId = UUID.randomUUID();
        this.orderType = orderType;
        this.stockEntry = stockEntry;
        this.user = user;
        this.transaction = transaction;
        this.orderDate = LocalDateTime.now();
    }
}
