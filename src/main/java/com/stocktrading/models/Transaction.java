package com.stocktrading.models;

import com.stocktrading.models.payments.PaymentProvider;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record Transaction(UUID transactionId, UUID userId, PaymentProvider paymentProvider, BigDecimal amount, LocalDateTime transactionTime) {

    public Transaction(UUID userId, PaymentProvider paymentProvider, BigDecimal amount) {
        this(UUID.randomUUID(), userId, paymentProvider, amount, LocalDateTime.now());
    }
}
