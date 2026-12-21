package com.stocktrading.services;

import com.stocktrading.models.Order;
import com.stocktrading.models.OrderType;
import com.stocktrading.models.Stock;
import com.stocktrading.models.StockEntry;
import com.stocktrading.models.Transaction;
import com.stocktrading.models.UPIPayment;
import com.stocktrading.models.User;
import com.stocktrading.session.SessionManager;

import javax.naming.InsufficientResourcesException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class UserService {
    private final SessionManager sessionManager;

    public UserService() { sessionManager = SessionManager.getInstance(); }

    public void addFunds(BigDecimal amount) {
        User user = getCurrentUser();
        user.addFunds(amount);
    }

    public BigDecimal getFunds() {
        User user = getCurrentUser();
        return user.getFunds();
    }

    public Order buyStock(Stock stock, int quantity) throws InsufficientResourcesException {
        User user = getCurrentUser();

        StockEntry stockEntry = new StockEntry(stock, getCurrentPrice(stock), quantity);

        if (stockEntry.getTotalAmount().compareTo(user.getFunds()) > 0)
            throw new InsufficientResourcesException("Not enough funds: " + stockEntry.getTotalAmount());

        Transaction transaction = new Transaction(new UPIPayment(), stockEntry.getTotalAmount());

        Order order = new Order(OrderType.BUY, stockEntry, user, transaction);

        user.buyStocks(stock, quantity, stockEntry.getTotalAmount());
        user.addOrder(order);

        return order;
    }

    public Order sellStock(Stock stock, int quantity) throws InsufficientResourcesException {
        User user = getCurrentUser();

        if (user.getStockQuantity(stock) < quantity)
            throw new InsufficientResourcesException("Not enough stocks");

        StockEntry stockEntry = new StockEntry(stock, getCurrentPrice(stock), quantity);

        Transaction transaction = new Transaction(new UPIPayment(), stockEntry.getTotalAmount());

        Order order = new Order(OrderType.SELL, stockEntry, user, transaction);

        user.sellStocks(stock, quantity,  stockEntry.getTotalAmount());
        user.addOrder(order);

        return order;
    }

    public Map<Stock, Integer> getStocks() {
        User user = getCurrentUser();
        return user.getStocks();
    }

    public User getCurrentUser() {
        if (!sessionManager.isLoggedIn()) {
            throw new IllegalStateException("Please log in first.");
        }

        return sessionManager.getCurrentUser();
    }

    public BigDecimal getCurrentPrice(Stock stock) {
        return BigDecimal.valueOf(50); // temporary simulating stock price
    }
}
