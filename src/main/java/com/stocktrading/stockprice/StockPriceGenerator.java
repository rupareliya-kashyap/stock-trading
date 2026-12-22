
package com.stocktrading.stockprice;

import com.stocktrading.models.Stock;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

public class StockPriceGenerator implements Runnable {

    private final Stock stock;
    private final StockPriceRepository repository;

    private BigDecimal currentPrice;

    public StockPriceGenerator(
            Stock stock,
            BigDecimal initialPrice,
            StockPriceRepository repository
    ) {
        this.stock = stock;
        this.currentPrice = initialPrice;
        this.repository = repository;
    }

    @Override
    public void run() {
        try {
            generateNextPrice();
        } catch (IOException e) {
            System.err.println(
                    "Failed to update price for "
                            + stock.getStockSymbol() + ": "
                            + e.getMessage()
            );
        }
    }

    private void generateNextPrice() throws IOException {

        // Random percentage between -0.5% and +0.5%
        double randomChange =
                ThreadLocalRandom.current().nextDouble(-0.005, 0.005);

        BigDecimal changePercentage = BigDecimal.valueOf(randomChange);

        BigDecimal multiplier = BigDecimal.ONE.add(changePercentage);

        BigDecimal newPrice = currentPrice.multiply(multiplier)
                                .setScale(2, RoundingMode.HALF_UP);

        // Stock price must never become zero or negative.
        if (newPrice.compareTo(new BigDecimal("0.01")) < 0) {
            newPrice = new BigDecimal("0.01");
        }

        // Persist first, then update in-memory price.
        repository.savePrice(stock, Instant.now(), newPrice);

        currentPrice = newPrice;

//        System.out.printf(
//                "[%s] New price: ₹%s%n",
//                stock.getStockSymbol(),
//                newPrice
//        );
    }
}
