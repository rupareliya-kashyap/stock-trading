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
        this(UUID.randomUUID(), orderType, stock, price, quantity, LocalDateTime.now());
    }

    public Order(UUID orderId, OrderType orderType, Stock stock, BigDecimal price, int quantity, LocalDateTime orderDate) {
        this.orderId = orderId;
        this.orderType = orderType;
        this.stock = stock;
        this.price = price;
        this.quantity = quantity;
        this.orderDate = orderDate;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public OrderType getOrderType() {
        return orderType;
    }

    public Stock getStock() {
        return stock;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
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
