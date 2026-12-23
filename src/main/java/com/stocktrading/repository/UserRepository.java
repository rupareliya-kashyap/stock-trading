package com.stocktrading.repository;

import com.stocktrading.models.Stock;
import com.stocktrading.models.StockEntry;
import com.stocktrading.models.User;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    void save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByUsername(String username);

    Optional<User> login(String username, String password);

    void addFunds(BigDecimal amount, User user);

    BigDecimal getFunds(User user);

    void buyStock(Stock stock, BigDecimal price, int quantity, BigDecimal totalCost, User user);

    void sellStock(Stock stock, int quantity, BigDecimal totalProceeds, User user);

    Map<Stock, StockEntry> getHoldings(User user);
}
