package com.stocktrading.models;

public record Stock(String stockSymbol, String company, String category) {
    public Stock(String stockSymbol, String company, String category) {
        this.stockSymbol = stockSymbol.toUpperCase();
        this.company = company;
        this.category = category;
    }
}
