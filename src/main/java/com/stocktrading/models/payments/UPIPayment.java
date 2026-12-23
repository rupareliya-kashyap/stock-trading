package com.stocktrading.models.payments;

import java.math.BigDecimal;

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

    @Override
    public boolean withdraw(BigDecimal amount) {
        System.out.println("Withdrawing " + amount.toString() + " using UPI.");
        return true;
    }

    @Override
    public String toString() {
        return "UPIPayment{}";
    }
}
