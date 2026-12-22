package com.stocktrading.models;

import com.stocktrading.exceptions.InsufficientFundsException;
import com.stocktrading.exceptions.InsufficientStockException;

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

    public void addFunds(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        this.funds = this.funds.add(amount);
    }

    public void reduceFunds(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (this.funds.compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient Funds");
        }
        this.funds = this.funds.subtract(amount);
    }

    public void addOrder(Order order) {
        orders.add(Objects.requireNonNull(order, "Order cannot be null"));
    }

    public StockEntry getStock(Stock stock) {
        return holdings.get(stock);
    }

    public void buyStock(Stock stock, BigDecimal price, int quantity) {
        Objects.requireNonNull(stock, "Stock cannot be null");
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        BigDecimal totalCost = price.multiply(BigDecimal.valueOf(quantity));
        reduceFunds(totalCost);

        holdings.merge(stock, new StockEntry(price, quantity),
                (existing, incoming) -> existing.addShares(price, quantity));
    }

    public void sellStock(Stock stock, BigDecimal price, int quantity) {
        Objects.requireNonNull(stock, "Stock cannot be null");
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        StockEntry existing = holdings.get(stock);
        if (existing == null || existing.quantity() < quantity) {
            throw new InsufficientStockException("Not enough stocks");
        }

        if (existing.quantity() == quantity) {
            holdings.remove(stock);
        } else {
            holdings.put(stock, existing.reduceShares(quantity));
        }

        addFunds(price.multiply(BigDecimal.valueOf(quantity)));
    }

    public Map<Stock, StockEntry> getHoldings() {
        return Map.copyOf(holdings);
    }

    public List<Order> getOrders() {
        return List.copyOf(orders);
    }

    public void addTransaction(Transaction transaction) {
        transactions.add(Objects.requireNonNull(transaction, "Transaction cannot be null"));
    }

    public List<Transaction> getTransactions() {
        return List.copyOf(transactions);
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
}
