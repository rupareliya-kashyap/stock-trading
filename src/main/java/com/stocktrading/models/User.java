package com.stocktrading.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class User {
    private final UUID userId;
    private final String username;
    private final String password;
    private BigDecimal funds;
    private final Map<Stock, StockEntry> holdings = new HashMap<>();
    private final List<Order> orders = new ArrayList<>();
    private final List<Transaction> transactions = new ArrayList<>();

    public User(String username, String password) {
        this.userId = UUID.randomUUID();
        this.username = username;
        this.password = password;
        this.funds = BigDecimal.ZERO;
    }

    public User(UUID userId, String username, String password, BigDecimal funds, Map<Stock, StockEntry> holdings, List<Order> orders, List<Transaction> transactions) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.funds = funds != null ? funds : BigDecimal.ZERO;
        if (holdings != null) {
            this.holdings.putAll(holdings);
        }
        if (orders != null) {
            this.orders.addAll(orders);
        }
        if (transactions != null) {
            this.transactions.addAll(transactions);
        }
    }

    public UUID getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public BigDecimal getFunds() {
        return funds;
    }

    public void setFunds(BigDecimal funds) {
        this.funds = funds;
    }

    public Map<Stock, StockEntry> getHoldings() {
        return Map.copyOf(holdings);
    }

    public StockEntry getHolding(Stock stock) {
        return holdings.get(stock);
    }

    public void addHolding(Stock stock, StockEntry entry) {
        holdings.put(stock, entry);
    }

    public void removeHolding(Stock stock) {
        holdings.remove(stock);
    }

    public List<Order> getOrders() {
        return List.copyOf(orders);
    }

    public void addOrder(Order order) {
        orders.add(order);
    }

    public List<Transaction> getTransactions() {
        return List.copyOf(transactions);
    }

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", funds=" + funds +
                ", holdings=" + holdings +
                ", orders=" + orders +
                ", transactions=" + transactions +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(userId, user.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(userId);
    }
}
