package com.stocktrading.repository.storage.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.stocktrading.models.Stock;
import com.stocktrading.models.StockEntry;
import com.stocktrading.models.User;
import com.stocktrading.repository.storage.UserStorage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class JsonUserStorage implements UserStorage {
    private final Path filePath;
    private final ObjectMapper objectMapper;

    public JsonUserStorage(Path filePath) {
        this.filePath = filePath;
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public List<User> loadAll() {
        if (Files.notExists(filePath)) {
            return List.of();
        }

        try {
            if (Files.size(filePath) == 0) {
                return List.of();
            }

            List<UserData> loaded = objectMapper.readValue(
                    filePath.toFile(),
                    new TypeReference<List<UserData>>() {}
            );

            return loaded.stream()
                    .map(this::toUser)
                    .toList();
        } catch (IOException ex) {
            throw new UncheckedIOException("Failed to load users from " + filePath, ex);
        }
    }

    @Override
    public void saveAll(Collection<User> users) {
        try {
            Path parent = filePath.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            List<UserData> snapshot = users.stream()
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

    private UserData toUserData(User user) {
        List<HoldingData> holdings = new ArrayList<>();
        for (Map.Entry<Stock, StockEntry> entry : user.getHoldings().entrySet()) {
            Stock stock = entry.getKey();
            StockEntry stockEntry = entry.getValue();
            holdings.add(new HoldingData(
                    new StockData(stock.stockSymbol(), stock.company(), stock.category()),
                    stockEntry.averagePurchasePrice(),
                    stockEntry.quantity()
            ));
        }

        return new UserData(
                user.getUserId(),
                user.getUsername(),
                user.getPassword(),
                user.getFunds(),
                holdings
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

        return new User(
                data.userId(),
                data.username(),
                data.password(),
                data.funds(),
                holdings
        );
    }

    private record StockData(String stockSymbol, String company, String category) {}

    private record HoldingData(StockData stock, BigDecimal averagePurchasePrice, int quantity) {}

    private record UserData(
            UUID userId,
            String username,
            String password,
            BigDecimal funds,
            List<HoldingData> holdings
    ) {}
}
