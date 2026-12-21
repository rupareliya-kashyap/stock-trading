package com.stocktrading.models;

import javax.naming.InsufficientResourcesException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class User {
    private UUID userId;
    private String username;
    private String password;
    private BigDecimal funds;
    private Map<Stock, Integer> stocks = new HashMap<>();
    List<Order> orders = new ArrayList<>();

    public User(String username, String password) {
        this.userId = UUID.randomUUID();
        this.username = username;
        this.password = password;
        this.funds = BigDecimal.ZERO;
    }

    public void addFunds(BigDecimal funds) {
        this.funds = this.funds.add(funds);
    }

    public BigDecimal getFunds() {
        return this.funds;
    }

    public void addOrder(Order order) {
        orders.add(order);
    }

    public void buyStocks(Stock stock, int quantity, BigDecimal price) {
        if (stocks.containsKey(stock)) {
            stocks.put(stock, stocks.get(stock) + quantity);
        }
        stocks.put(stock, quantity);
        funds = funds.subtract(price);
    }

    public void sellStocks(Stock stock, int quantity, BigDecimal price) {
        stocks.put(stock, stocks.get(stock) - quantity);
        funds = funds.add(price);
    }

    public int getStockQuantity(Stock stock) {
        if (stocks.containsKey(stock)) {
            return stocks.get(stock);
        }

        return 0;
    }

    public Map<Stock, Integer> getStocks() {
        return stocks;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() { return password; }
}
