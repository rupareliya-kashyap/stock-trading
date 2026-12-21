package com.stocktrading.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {
    private final UUID transactionId;
    private final PaymentProvider paymentProvider;
    private final BigDecimal amount;
    private final LocalDateTime localDateTime;

    public Transaction(PaymentProvider paymentProvider, BigDecimal amount) {
        this.transactionId = UUID.randomUUID();
        this.paymentProvider = paymentProvider;
        this.amount = amount;
        this.localDateTime = LocalDateTime.now();
    }
}
