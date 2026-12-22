package com.stocktrading.repository.impl;

import com.stocktrading.models.Order;
import com.stocktrading.models.OrderType;
import com.stocktrading.models.Stock;
import com.stocktrading.models.StockEntry;
import com.stocktrading.models.Transaction;
import com.stocktrading.models.User;
import com.stocktrading.repository.UserRepository;
import com.stocktrading.repository.UserStorage;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryUserRepository implements UserRepository {
    private final Map<UUID, User> users = new ConcurrentHashMap<>();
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
        persist();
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
    public void addFunds(BigDecimal amount, Transaction transaction, User user) {
        synchronized (user) {
            user.addFunds(amount);
            user.addTransaction(transaction);
        }
        persist();
    }

    @Override
    public BigDecimal getFunds(User user) {
        return user.getFunds();
    }

    @Override
    public StockEntry getStock(Stock stock, User user) {
        return user.getStock(stock);
    }

    @Override
    public Order buyStock(Stock stock, BigDecimal price, int quantity, User user) {
        Order order = new Order(OrderType.BUY, stock, price, quantity);
        synchronized (user) {
            user.buyStock(stock, price, quantity);
            user.addOrder(order);
        }
        persist();
        return order;
    }

    @Override
    public Order sellStock(Stock stock, BigDecimal price, int quantity, User user) {
        Order order = new Order(OrderType.SELL, stock, price, quantity);
        synchronized (user) {
            user.sellStock(stock, price, quantity);
            user.addOrder(order);
        }
        persist();
        return order;
    }

    @Override
    public Map<Stock, StockEntry> getHoldings(User user) {
        return user.getHoldings();
    }

    @Override
    public List<Order> getOrders(User user) {
        return user.getOrders();
    }

    @Override
    public List<Transaction> getTransactions(User user) {
        return user.getTransactions();
    }
}
