package com.stocktrading.repository;

import com.stocktrading.models.Order;
import com.stocktrading.models.Stock;
import com.stocktrading.models.StockEntry;
import com.stocktrading.models.Transaction;
import com.stocktrading.models.User;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    void save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByUsername(String username);

    Optional<User> login(String username, String password);

    void addFunds(BigDecimal amount, Transaction transaction, User user);

    BigDecimal getFunds(User user);

    Order buyStock(Order order, BigDecimal totalCost, User user);

    Order sellStock(Order order, BigDecimal totalProceeds, User user);

    Map<Stock, StockEntry> getHoldings(User user);

    List<Order> getOrders(User user);

    List<Transaction> getTransactions(User user);
}
