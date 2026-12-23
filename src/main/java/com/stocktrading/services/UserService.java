package com.stocktrading.services;

import com.stocktrading.models.Order;
import com.stocktrading.models.OrderType;
import com.stocktrading.models.Stock;
import com.stocktrading.models.StockEntry;
import com.stocktrading.models.Transaction;
import com.stocktrading.models.User;
import com.stocktrading.models.payments.PaymentProvider;
import com.stocktrading.repository.UserRepository;
import com.stocktrading.session.SessionManager;
import com.stocktrading.stockprice.StockPriceManager;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class UserService {
    private final SessionManager sessionManager;
    private final UserRepository userRepository;
    private final StockPriceManager stockPriceManager;

    public UserService(UserRepository userRepository, StockPriceManager stockPriceManager) {
        this.sessionManager = SessionManager.getInstance();
        this.userRepository = userRepository;
        this.stockPriceManager = stockPriceManager;
    }

    public void addFunds(BigDecimal amount, PaymentProvider paymentProvider) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (paymentProvider == null) {
            throw new IllegalArgumentException("Payment provider is required");
        }
        if (!paymentProvider.pay(amount)) {
            throw new IllegalStateException("Payment failed");
        }

        User user = getCurrentUser();
        Transaction transaction = new Transaction(paymentProvider, amount);
        userRepository.addFunds(amount, transaction, user);
    }

    public BigDecimal getFunds() {
        return userRepository.getFunds(getCurrentUser());
    }

    public Order buyStock(Stock stock, int quantity) {
        if(stock == null)
            throw new NullPointerException("Stock cannot be null");

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        User user = getCurrentUser();
        BigDecimal price = getCurrentPrice(stock);
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Stock Price must be greater than zero");
        }

        BigDecimal totalCost = price.multiply(BigDecimal.valueOf(quantity));
        Order order = new Order(OrderType.BUY, stock, price, quantity);
        return userRepository.buyStock(order, totalCost, user);
    }

    public Order sellStock(Stock stock, int quantity) {
        if(stock == null)
            throw new NullPointerException("Stock cannot be null");
        
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        User user = getCurrentUser();
        BigDecimal price = getCurrentPrice(stock);
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }

        BigDecimal totalProceeds = price.multiply(BigDecimal.valueOf(quantity));
        Order order = new Order(OrderType.SELL, stock, price, quantity);
        return userRepository.sellStock(order, totalProceeds, user);
    }

    public Map<Stock, StockEntry> getHoldings() {
        return userRepository.getHoldings(getCurrentUser());
    }

    public List<Order> getOrders() {
        return userRepository.getOrders(getCurrentUser());
    }

    public List<Transaction> getTransactions() {
        return userRepository.getTransactions(getCurrentUser());
    }

    public User getCurrentUser() {
        if (!sessionManager.isLoggedIn()) {
            throw new IllegalStateException("Please log in first.");
        }

        return sessionManager.getCurrentUser();
    }

    public BigDecimal getCurrentPrice(Stock stock) {
        try {
            return stockPriceManager.getCurrentPrice(stock);
        } catch (IOException ex) {
            throw new UncheckedIOException("Failed to fetch price for " + stock.stockSymbol(), ex);
        }
    }
}
