package com.stocktrading.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Order {
    private final UUID orderId;
    private final OrderType orderType;
    private final Stock stock;
    private final BigDecimal price;
    private final int quantity;
    private final LocalDateTime orderDate;

    public Order(OrderType orderType, Stock stock, BigDecimal price, int quantity) {
        this.orderId = UUID.randomUUID();
        this.orderType = orderType;
        this.stock = stock;
        this.price = price;
        this.quantity = quantity;
        this.orderDate = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId=" + orderId +
                ", orderType=" + orderType +
                ", stock=" + stock +
                ", price=" + price +
                ", quantity=" + quantity +
                ", orderDate=" + orderDate +
                '}';
    }
}
