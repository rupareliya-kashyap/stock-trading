package com.stocktrading.models;

import com.stocktrading.models.payments.PaymentProvider;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {
    private final UUID transactionId;
    private final PaymentProvider paymentProvider;
    private final BigDecimal amount;
    private final LocalDateTime localDateTime;

    public Transaction(PaymentProvider paymentProvider, BigDecimal amount) {
        this(UUID.randomUUID(), paymentProvider, amount, LocalDateTime.now());
    }

    public Transaction(UUID transactionId, PaymentProvider paymentProvider, BigDecimal amount, LocalDateTime localDateTime) {
        this.transactionId = transactionId;
        this.paymentProvider = paymentProvider;
        this.amount = amount;
        this.localDateTime = localDateTime;
    }

    public UUID getTransactionId() {
        return transactionId;
    }

    public PaymentProvider getPaymentProvider() {
        return paymentProvider;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getLocalDateTime() {
        return localDateTime;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "transactionId=" + transactionId +
                ", paymentProvider=" + paymentProvider +
                ", amount=" + amount +
                ", localDateTime=" + localDateTime +
                '}';
    }
}
