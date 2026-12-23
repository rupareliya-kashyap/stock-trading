package com.stocktrading.models.payments;

import java.math.BigDecimal;

public interface PaymentProvider {
    boolean pay(BigDecimal amount);

    boolean withdraw(BigDecimal amount);
}
