package com.stocktrading.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

    public User(UUID userId,
                String username,
                String password,
                BigDecimal funds,
                Map<Stock, StockEntry> holdings,
                List<Order> orders,
                List<Transaction> transactions) {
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

    public void addFunds(BigDecimal funds) {
        this.funds = this.funds.add(funds);
    }

    public void reduceFunds(BigDecimal amount) {
        this.funds = this.funds.subtract(amount);
    }

    public void addOrder(Order order) {
        orders.add(order);
    }
    
    public StockEntry getStock(Stock stock) {
        return holdings.get(stock);
    }

    public void buyStock(Stock stock, BigDecimal price, int quantity) {
        BigDecimal totalCost = price.multiply(BigDecimal.valueOf(quantity));
        reduceFunds(totalCost);

        holdings.merge(stock, new StockEntry(price, quantity),
                (existing, incoming) -> existing.addShares(price, quantity));
    }

    public void sellStock(Stock stock, BigDecimal price, int quantity) {
        StockEntry existing = holdings.get(stock);
        if (existing == null || existing.quantity() < quantity) {
            throw new IllegalStateException("Not enough stocks");
        }

        if (existing.quantity() == quantity) {
            holdings.remove(stock);
        } else {
            holdings.put(stock, existing.reduceShares(quantity));
        }

        addFunds(price.multiply(BigDecimal.valueOf(quantity)));
    }

    public Map<Stock, StockEntry> getHoldings() {
        return Collections.unmodifiableMap(holdings);
    }

    public List<Order> getOrders() {
        return Collections.unmodifiableList(orders);
    }

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", funds=" + funds +
                ", holdings=" + holdings +
                ", orders=" + orders +
                ", transactions=" + transactions +
                '}';
    }
}
