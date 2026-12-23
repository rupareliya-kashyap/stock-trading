package com.stocktrading.repository.impl;

import com.stocktrading.exceptions.InsufficientFundsException;
import com.stocktrading.exceptions.InsufficientStockException;
import com.stocktrading.models.Stock;
import com.stocktrading.models.StockEntry;
import com.stocktrading.models.User;
import com.stocktrading.repository.UserRepository;
import com.stocktrading.repository.storage.UserStorage;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class InMemoryUserRepository implements UserRepository {
    private final Map<UUID, User> users = new HashMap<>();
    private final UserStorage userStorage;

    public InMemoryUserRepository(UserStorage userStorage) {
        this.userStorage = userStorage;
        if (this.userStorage != null) {
            for (User user : this.userStorage.loadAll()) {
                users.put(user.getUserId(), user);
            }
        }
    }

    public void persist() {
        if (userStorage != null) {
            userStorage.saveAll(users.values());
        }
    }

    @Override
    public void save(User user) {
        users.put(user.getUserId(), user);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return Optional.ofNullable(users.get(id));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return users.values()
                .stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst();
    }

    @Override
    public Optional<User> login(String username, String password) {
        Optional<User> user = findByUsername(username);
        if (user.isPresent() && user.get().getPassword().equals(password)) {
            return user;
        }

        return Optional.empty();
    }

    @Override
    public void addFunds(BigDecimal amount, User user) {
        user.setFunds(user.getFunds().add(amount));
    }

    @Override
    public BigDecimal getFunds(User user) {
        return user.getFunds();
    }

    @Override
    public void buyStock(Stock stock, BigDecimal price, int quantity, BigDecimal totalCost, User user) {
        if (user.getFunds().compareTo(totalCost) < 0) {
            throw new InsufficientFundsException("Insufficient Funds");
        }

        StockEntry existing = user.getHolding(stock);
        StockEntry updated = (existing == null)
                ? new StockEntry(price, quantity)
                : existing.addShares(price, quantity);

        user.setFunds(user.getFunds().subtract(totalCost));
        user.addHolding(stock, updated);
    }

    @Override
    public void sellStock(Stock stock, int quantity, BigDecimal totalProceeds, User user) {
        StockEntry existing = user.getHolding(stock);
        if (existing == null || existing.quantity() < quantity) {
            throw new InsufficientStockException("Not enough stocks");
        }

        if (existing.quantity() == quantity) {
            user.removeHolding(stock);
        } else {
            user.addHolding(stock, existing.reduceShares(quantity));
        }

        user.setFunds(user.getFunds().add(totalProceeds));
    }

    @Override
    public Map<Stock, StockEntry> getHoldings(User user) {
        return user.getHoldings();
    }
}
