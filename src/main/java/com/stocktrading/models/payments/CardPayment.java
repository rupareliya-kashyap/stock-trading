package com.stocktrading.models.payments;

import java.math.BigDecimal;

public class CardPayment implements PaymentProvider {
//    private final String cardNumber;
//    private final String expiryMonth;
//    private final String expiryYear;
//    private final String cvv;
//
//    public  CardPayment(String cardNumber, String expiryMonth, String expiryYear, String cvv) {
//        this.cardNumber = cardNumber;
//        this.expiryMonth = expiryMonth;
//        this.expiryYear = expiryYear;
//        this.cvv = cvv;
//    }

    @Override
    public boolean pay(BigDecimal amount) {
        System.out.println("Paying " + amount.toString() + " using Card.");
        return true;
    }

    @Override
    public boolean withdraw(BigDecimal amount) {
        System.out.println("Withdrawing " + amount.toString() + " using Card.");
        return true;
    }

    @Override
    public String toString() {
        return "CardPayment{}";
    }
}
