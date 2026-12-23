package com.stocktrading.repository.storage.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.stocktrading.models.Transaction;
import com.stocktrading.models.payments.CardPayment;
import com.stocktrading.models.payments.PaymentProvider;
import com.stocktrading.models.payments.UPIPayment;
import com.stocktrading.repository.storage.TransactionStorage;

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

public class JsonTransactionStorage implements TransactionStorage {
    private final Path filePath;
    private final ObjectMapper objectMapper;

    public JsonTransactionStorage(Path filePath) {
        this.filePath = filePath;
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public List<Transaction> loadAll() {
        if (Files.notExists(filePath)) {
            return List.of();
        }

        try {
            if (Files.size(filePath) == 0) {
                return List.of();
            }

            List<TransactionData> loaded = objectMapper.readValue(
                    filePath.toFile(),
                    new TypeReference<List<TransactionData>>() {}
            );

            return loaded.stream()
                    .map(this::toTransaction)
                    .toList();
        } catch (IOException ex) {
            throw new UncheckedIOException("Failed to load transactions from " + filePath, ex);
        }
    }

    @Override
    public void saveAll(Collection<Transaction> transactions) {
        try {
            Path parent = filePath.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            List<TransactionData> snapshot = transactions.stream()
                    .map(this::toTransactionData)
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
            throw new UncheckedIOException("Failed to save transactions to " + filePath, ex);
        }
    }

    private TransactionData toTransactionData(Transaction tx) {
        return new TransactionData(
                tx.transactionId(),
                tx.userId(),
                serializePaymentProvider(tx.paymentProvider()),
                tx.amount(),
                tx.transactionTime()
        );
    }

    private Transaction toTransaction(TransactionData tx) {
        PaymentProvider provider = deserializePaymentProvider(tx.paymentProvider());
        return new Transaction(tx.transactionId(), tx.userId(), provider, tx.amount(), tx.transactionTime());
    }

    private String serializePaymentProvider(PaymentProvider provider) {
        if (provider instanceof CardPayment) {
            return "CARD";
        }
        if (provider instanceof UPIPayment) {
            return "UPI";
        }
        throw new IllegalArgumentException("Unsupported payment provider: " + provider);
    }

    private PaymentProvider deserializePaymentProvider(String providerName) {
        return switch (providerName) {
            case "CARD" -> new CardPayment();
            case "UPI" -> new UPIPayment();
            default -> throw new IllegalArgumentException("Unknown payment provider: " + providerName);
        };
    }

    private record TransactionData(
            UUID transactionId,
            UUID userId,
            String paymentProvider,
            BigDecimal amount,
            LocalDateTime transactionTime
    ) {}
}
