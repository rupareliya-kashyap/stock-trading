package com.stocktrading.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class User {
    private UUID userId;
    private String username;
    private String password;
    private BigDecimal funds;
    List<Stock> portfolio = new ArrayList<>();
    List<Transaction> transactions = new ArrayList<>();
    List<Order> orders = new ArrayList<>();

    public User(String username, String password) {
        this.userId = UUID.randomUUID();
        this.username = username;
        this.password = password;
        this.funds = BigDecimal.ZERO;
    }

    public void addFunds(BigDecimal funds) {
        this.funds = funds.add(funds);
    }

    public BigDecimal getFunds() {
        return this.funds;
    }

    public void buyStock(Stock stock) {
        portfolio.add(stock);
    }

    public boolean sellStock(Stock stock) {
        return portfolio.remove(stock);
    }

    public List<Stock> getPortfolio() {
        return portfolio;
    }

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public void addOrder(Order order) {
        orders.add(order);
    }

    public List<Order> getOrders() {
        return orders;
    }

    public String getUsername() {
        return username;
    }
}
