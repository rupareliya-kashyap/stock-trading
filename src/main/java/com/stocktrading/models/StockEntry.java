package com.stocktrading.models;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record StockEntry(BigDecimal averagePurchasePrice, int quantity) {
    public StockEntry addShares(BigDecimal buyPrice, int buyQuantity) {
        int newQuantity = this.quantity + buyQuantity;
        BigDecimal totalCost = this.averagePurchasePrice.multiply(BigDecimal.valueOf(this.quantity))
                .add(buyPrice.multiply(BigDecimal.valueOf(buyQuantity)));
        BigDecimal newAvg = totalCost.divide(BigDecimal.valueOf(newQuantity), 2, RoundingMode.HALF_UP);
        return new StockEntry(newAvg, newQuantity);
    }

    public StockEntry reduceShares(int sellQuantity) {
        // Average purchase price stays the same when selling
        return new StockEntry(this.averagePurchasePrice, this.quantity - sellQuantity);
    }
}