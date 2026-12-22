package com.stocktrading.models;

import java.util.Objects;

public class Stock {
    private final String stockSymbol;
    private final String company;
    private final String category;

    public Stock(String stockSymbol, String company, String category) {
        this.stockSymbol = stockSymbol.toUpperCase();
        this.company = company;
        this.category = category;
    }

    public String getStockSymbol() {
        return stockSymbol;
    }

    public String getCompany() {
        return company;
    }

    public String getCategory() {
        return category;
    }

    @Override
    public String toString() {
        return "Stock{" +
                "stockSymbol='" + stockSymbol + '\'' +
                ", company='" + company + '\'' +
                ", category='" + category + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Stock stock = (Stock) o;
        return stockSymbol.equals(stock.stockSymbol);
    }

    @Override
    public int hashCode() {
        return Objects.hash(stockSymbol);
    }
}
