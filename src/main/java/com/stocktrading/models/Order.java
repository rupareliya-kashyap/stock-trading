package com.stocktrading.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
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
        this.orderId = Objects.requireNonNull(orderId, "Order ID cannot be null");
        this.orderType = Objects.requireNonNull(orderType, "Order type cannot be null");
        this.stock = Objects.requireNonNull(stock, "Stock cannot be null");
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        this.price = price;
        this.quantity = quantity;
        this.orderDate = Objects.requireNonNull(orderDate, "Order date cannot be null");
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
