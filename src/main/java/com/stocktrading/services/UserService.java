package com.stocktrading.services;

import com.stocktrading.exceptions.InsufficientFundsException;
import com.stocktrading.exceptions.InsufficientStockException;
import com.stocktrading.models.Order;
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
        sessionManager = SessionManager.getInstance();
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
        User user = getCurrentUser();
        return userRepository.getFunds(user);
    }

    public Order buyStock(Stock stock, int quantity) {
        if (quantity <= 0)
            throw new IllegalArgumentException("Quantity must be positive");

        User user = getCurrentUser();

        BigDecimal price = getCurrentPrice(stock);
        BigDecimal totalPrice = price.multiply(BigDecimal.valueOf(quantity));

        if (totalPrice.compareTo(getFunds()) > 0) {
            throw new InsufficientFundsException("Insufficient Funds");
        }

        return userRepository.buyStock(stock, price, quantity, user);
    }

    public Order sellStock(Stock stock, int quantity) {
        if (quantity <= 0)
            throw new IllegalArgumentException("Quantity must be positive");

        User user = getCurrentUser();

        StockEntry entry = user.getStock(stock);
        if (entry == null || entry.quantity() < quantity) {
            throw new InsufficientStockException("Not enough stocks");
        }

        BigDecimal price = getCurrentPrice(stock);

       return userRepository.sellStock(stock, price, quantity, user);
    }

    public Map<Stock, StockEntry> getHoldings() {
        User user = getCurrentUser();
        return userRepository.getHoldings(user);
    }

    public List<Order> getOrders() {
        User user = getCurrentUser();
        return userRepository.getOrders(user);
    }

    public List<Transaction> getTransactions() {
        User user = getCurrentUser();
        return userRepository.getTransactions(user);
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
