package com.stocktrading.models;

import java.math.BigDecimal;
import java.util.UUID;

public class UPIPayment implements PaymentProvider {
//    private final String customerUpiId;
//    private final String merchantUpiId;
//
//    public UPIPayment(String  customerUpiId, String merchantUpiId) {
//        this.customerUpiId = customerUpiId;
//        this.merchantUpiId = merchantUpiId;
//    }

    @Override
    public boolean pay(BigDecimal amount) {
        System.out.println("Paying " + amount.toString() + " using UPI.");
        return true;
    }
}
