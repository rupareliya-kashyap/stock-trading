package com.stocktrading.models;

import java.math.BigDecimal;

public class StockEntry {
    private Stock stock;
    private BigDecimal price;
    private int quantity;

    public StockEntry(Stock stock, BigDecimal price, int quantity) {
        this.stock = stock;
        this.price = price;
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "Stock: " + stock.getStockSymbol() + ", Quantity: " + quantity + ", Price: " + price;
    }

    public BigDecimal getTotalAmount() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}
