package com.stocktrading.repository.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.stocktrading.models.Order;
import com.stocktrading.models.OrderType;
import com.stocktrading.models.Stock;
import com.stocktrading.models.StockEntry;
import com.stocktrading.models.User;
import com.stocktrading.repository.UserRepository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class FileUserRepository implements UserRepository {
    private final Path filePath;
    private final ObjectMapper objectMapper;
    private final Map<UUID, User> users = new ConcurrentHashMap<>();
    private final Object fileLock = new Object();

    public FileUserRepository(Path filePath) {
        this.filePath = filePath;
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(SerializationFeature.INDENT_OUTPUT);

        loadUsers();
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
    public void addFunds(BigDecimal amount, User user) {
        synchronized (user) {
            user.addFunds(amount);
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

    public void persist() {
        synchronized (fileLock) {
            try {
                Path parent = filePath.toAbsolutePath().getParent();
                if (parent != null) {
                    Files.createDirectories(parent);
                }

                List<UserData> snapshot = users.values().stream()
                        .map(this::toUserData)
                        .toList();

                Path tempFile = filePath.resolveSibling(filePath.getFileName() + ".tmp");
                objectMapper.writeValue(tempFile.toFile(), snapshot);

                try {
                    Files.move(tempFile, filePath,
                            StandardCopyOption.REPLACE_EXISTING,
                            StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(tempFile, filePath, StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException ex) {
                throw new UncheckedIOException("Failed to save users to " + filePath, ex);
            }
        }
    }

    private void loadUsers() {
        synchronized (fileLock) {
            if (Files.notExists(filePath)) {
                return;
            }

            try {
                if (Files.size(filePath) == 0) {
                    return;
                }

                List<UserData> loaded = objectMapper.readValue(
                        filePath.toFile(),
                        new TypeReference<List<UserData>>() {}
                );

                for (UserData data : loaded) {
                    User user = toUser(data);
                    users.put(user.getUserId(), user);
                }
            } catch (IOException ex) {
                throw new UncheckedIOException("Failed to load users from " + filePath, ex);
            }
        }
    }

    private UserData toUserData(User user) {
        List<HoldingData> holdings = new ArrayList<>();
        for (Map.Entry<Stock, StockEntry> entry : user.getHoldings().entrySet()) {
            Stock stock = entry.getKey();
            StockEntry stockEntry = entry.getValue();
            holdings.add(new HoldingData(
                    new StockData(stock.getStockSymbol(), stock.getCompany(), stock.getCategory()),
                    stockEntry.averagePurchasePrice(),
                    stockEntry.quantity()
            ));
        }

        List<OrderData> orders = user.getOrders().stream()
                .map(order -> new OrderData(
                        order.getOrderId(),
                        order.getOrderType(),
                        new StockData(
                                order.getStock().getStockSymbol(),
                                order.getStock().getCompany(),
                                order.getStock().getCategory()
                        ),
                        order.getPrice(),
                        order.getQuantity(),
                        order.getOrderDate()
                ))
                .toList();

        return new UserData(
                user.getUserId(),
                user.getUsername(),
                user.getPassword(),
                user.getFunds(),
                holdings,
                orders
        );
    }

    private User toUser(UserData data) {
        Map<Stock, StockEntry> holdings = new HashMap<>();
        if (data.holdings() != null) {
            for (HoldingData h : data.holdings()) {
                Stock stock = new Stock(h.stock().stockSymbol(), h.stock().company(), h.stock().category());
                holdings.put(stock, new StockEntry(h.averagePurchasePrice(), h.quantity()));
            }
        }

        List<Order> orders = new ArrayList<>();
        if (data.orders() != null) {
            for (OrderData o : data.orders()) {
                Stock stock = new Stock(o.stock().stockSymbol(), o.stock().company(), o.stock().category());
                orders.add(new Order(o.orderId(), o.orderType(), stock, o.price(), o.quantity(), o.orderDate()));
            }
        }

        return new User(
                data.userId(),
                data.username(),
                data.password(),
                data.funds(),
                holdings,
                orders
        );
    }

    private record StockData(String stockSymbol, String company, String category) {}

    private record HoldingData(StockData stock, BigDecimal averagePurchasePrice, int quantity) {}

    private record OrderData(
            UUID orderId,
            OrderType orderType,
            StockData stock,
            BigDecimal price,
            int quantity,
            LocalDateTime orderDate
    ) {}

    private record UserData(
            UUID userId,
            String username,
            String password,
            BigDecimal funds,
            List<HoldingData> holdings,
            List<OrderData> orders
    ) {}
}
