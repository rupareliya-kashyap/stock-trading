package com.stocktrading.models;

public class Stock {
    private String stockSymbol;
    private String company;
    private String category;
    private int quantity;

    public Stock(String stockSymbol, String company, String category, int quantity) {
        this.stockSymbol = stockSymbol;
        this.company = company;
        this.category = category;
        this.quantity = quantity;
    }
}
