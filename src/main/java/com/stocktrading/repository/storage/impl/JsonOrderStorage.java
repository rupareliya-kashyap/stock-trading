package com.stocktrading.repository.storage.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.stocktrading.models.Order;
import com.stocktrading.models.OrderType;
import com.stocktrading.models.Stock;
import com.stocktrading.repository.storage.OrderStorage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class JsonOrderStorage implements OrderStorage {
    private final Path filePath;
    private final ObjectMapper objectMapper;

    public JsonOrderStorage(Path filePath) {
        this.filePath = filePath;
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public List<Order> loadAll() {
        if (Files.notExists(filePath)) {
            return List.of();
        }

        try {
            if (Files.size(filePath) == 0) {
                return List.of();
            }

            List<OrderData> loaded = objectMapper.readValue(
                    filePath.toFile(),
                    new TypeReference<List<OrderData>>() {}
            );

            return loaded.stream()
                    .map(this::toOrder)
                    .toList();
        } catch (IOException ex) {
            throw new UncheckedIOException("Failed to load orders from " + filePath, ex);
        }
    }

    @Override
    public void saveAll(Collection<Order> orders) {
        try {
            Path parent = filePath.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            List<OrderData> snapshot = orders.stream()
                    .map(this::toOrderData)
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
            throw new UncheckedIOException("Failed to save orders to " + filePath, ex);
        }
    }

    private OrderData toOrderData(Order order) {
        return new OrderData(
                order.orderId(),
                order.userId(),
                order.orderType(),
                new StockData(
                        order.stock().stockSymbol(),
                        order.stock().company(),
                        order.stock().category()
                ),
                order.price(),
                order.quantity(),
                order.orderDate()
        );
    }

    private Order toOrder(OrderData o) {
        Stock stock = new Stock(o.stock().stockSymbol(), o.stock().company(), o.stock().category());
        return new Order(o.orderId(), o.userId(), o.orderType(), stock, o.price(), o.quantity(), o.orderDate());
    }

    private record StockData(String stockSymbol, String company, String category) {}

    private record OrderData(
            UUID orderId,
            UUID userId,
            OrderType orderType,
            StockData stock,
            BigDecimal price,
            int quantity,
            LocalDateTime orderDate
    ) {}
}
