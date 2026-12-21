package com.stocktrading.models;

import java.util.Objects;

public class Stock {
    private String stockSymbol;
    private String company;
    private String category;

    public Stock(String stockSymbol, String company, String category) {
        this.stockSymbol = stockSymbol;
        this.company = company;
        this.category = category;
    }

    public String getStockSymbol() {
        return stockSymbol;
    }

    public String getCompany() {
        return company;
    }

    @Override
    public String toString() {
        return "Symbol: " +  stockSymbol + ", Company: " + company + ", Category: " + category;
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
        return Objects.hash(stockSymbol, company, category);
    }
}
