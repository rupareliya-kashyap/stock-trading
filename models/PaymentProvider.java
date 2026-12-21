package models;

import java.math.BigDecimal;

public interface PaymentProvider {
    boolean pay(BigDecimal amount);
}
