
package com.stocktrading.stockprice;

import com.stocktrading.models.Stock;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;

public class StockPriceManager implements AutoCloseable {

    private final StockPriceRepository repository;
    private final ScheduledExecutorService executorService;
    private final List<Stock> stocks;
    private final Map<String, BigDecimal> initialPrices;
    private final List<ScheduledFuture<?>> scheduledTasks = new ArrayList<>();

    private boolean started = false;

    public StockPriceManager(
            List<Stock> stocks,
            Map<String, BigDecimal> initialPrices,
            StockPriceRepository repository
    ) {
        this.stocks = List.copyOf(stocks);
        this.initialPrices = Map.copyOf(initialPrices);
        this.repository = repository;

        this.executorService = Executors.newScheduledThreadPool(stocks.size());
    }

    public synchronized void start() throws IOException {
        if (started) {
            return;
        }

        // Initialize each stock with its previous or initial price.
        List<StockPriceGenerator> generators = new ArrayList<>();

        for (Stock stock : stocks) {
            BigDecimal initialPrice = initialPrices.get(stock.getStockSymbol());

            if (initialPrice == null || initialPrice.signum() <= 0) {
                throw new IllegalArgumentException(
                        "Missing or invalid initial price for " + stock.getStockSymbol()
                );
            }

            BigDecimal currentPrice = repository.getLatestPrice(stock)
                                        .orElse(initialPrice);

            if (repository.getLatestPrice(stock).isEmpty()) {
                repository.savePrice(
                        stock,
                        java.time.Instant.now(),
                        initialPrice
                );
            }

            generators.add(
                    new StockPriceGenerator(
                            stock,
                            currentPrice,
                            repository
                    )
            );
        }

        // Start one independent scheduled task per stock.
        try {
            for (StockPriceGenerator generator : generators) {

                ScheduledFuture<?> task =
                        executorService.scheduleAtFixedRate(
                                generator,
                                1,
                                1,
                                TimeUnit.SECONDS
                        );

                scheduledTasks.add(task);
            }

            started = true;

            System.out.println(
                    "Stock price generation started."
            );

        } catch (RuntimeException e) {
            scheduledTasks.forEach(task -> task.cancel(false));
            scheduledTasks.clear();
            throw e;
        }
    }

    public BigDecimal getCurrentPrice(Stock stock)
            throws IOException {

        return repository.getLatestPrice(stock)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "No price available for "
                                        + stock.getStockSymbol()
                        )
                );
    }

    public synchronized void stop() {

        if (!started) {
            return;
        }

        scheduledTasks.forEach(task -> task.cancel(false));
        scheduledTasks.clear();

        executorService.shutdown();

        try {
            if (!executorService.awaitTermination(
                    5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }

        started = false;

        System.out.println(
                "Stock price generation stopped."
        );
    }

    @Override
    public void close() {
        stop();
    }
}
