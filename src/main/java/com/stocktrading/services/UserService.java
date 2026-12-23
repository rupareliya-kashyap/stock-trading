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
import java.util.Objects;

public class UserService {
    private final SessionManager sessionManager;
    private final UserRepository userRepository;
    private final StockPriceManager stockPriceManager;
    private final OrderService orderService;
    private final TransactionService transactionService;

    public UserService(
            UserRepository userRepository,
            StockPriceManager stockPriceManager,
            OrderService orderService,
            TransactionService transactionService
    ) {
        this.sessionManager = SessionManager.getInstance();
        this.userRepository = userRepository;
        this.stockPriceManager = stockPriceManager;
        this.orderService = orderService;
        this.transactionService = transactionService;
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
        userRepository.addFunds(amount, user);
        Transaction transaction = new Transaction(user.getUserId(), paymentProvider, amount);
        transactionService.recordTransaction(transaction);
    }

    public BigDecimal getFunds() {
        return userRepository.getFunds(getCurrentUser());
    }

    public Order buyStock(Stock stock, int quantity) {
        Objects.requireNonNull(stock, "Stock cannot be null");
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        User user = getCurrentUser();
        BigDecimal price = getCurrentPrice(stock);
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }

        BigDecimal totalCost = price.multiply(BigDecimal.valueOf(quantity));
        userRepository.buyStock(stock, price, quantity, totalCost, user);
        Order order = new Order(user.getUserId(), OrderType.BUY, stock, price, quantity);
        return orderService.recordOrder(order);
    }

    public Order sellStock(Stock stock, int quantity) {
        Objects.requireNonNull(stock, "Stock cannot be null");
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        User user = getCurrentUser();
        BigDecimal price = getCurrentPrice(stock);
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }

        BigDecimal totalProceeds = price.multiply(BigDecimal.valueOf(quantity));
        userRepository.sellStock(stock, quantity, totalProceeds, user);
        Order order = new Order(user.getUserId(), OrderType.SELL, stock, price, quantity);
        return orderService.recordOrder(order);
    }

    public Map<Stock, StockEntry> getHoldings() {
        return userRepository.getHoldings(getCurrentUser());
    }

    public List<Order> getOrders() {
        return orderService.getOrdersByUserId(getCurrentUser().getUserId());
    }

    public List<Transaction> getTransactions() {
        return transactionService.getTransactionsByUserId(getCurrentUser().getUserId());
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
