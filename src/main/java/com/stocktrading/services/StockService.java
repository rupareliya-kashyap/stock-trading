package com.stocktrading.services;

import com.stocktrading.models.Stock;
import com.stocktrading.repository.StockRepository;

import java.util.List;

public class StockService {
    private final StockRepository stockRepository;

    public StockService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    public void addStock(Stock stock) {
        if (stock == null)
            throw new IllegalArgumentException("Stock is null");

        stockRepository.addStock(stock);
    }

    public List<Stock> getStockList() {
        return stockRepository.getStockList();
    }
}
