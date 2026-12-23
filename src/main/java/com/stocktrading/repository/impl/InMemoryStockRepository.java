package com.stocktrading.repository.impl;

import com.stocktrading.models.Stock;
import com.stocktrading.repository.StockRepository;

import java.util.ArrayList;
import java.util.List;

public class InMemoryStockRepository implements StockRepository {
    private final List<Stock> stocks = new ArrayList<>();

    @Override
    public void addStock(Stock stock) {
        stocks.add(stock);
    }

    @Override
    public List<Stock> getStockList() {
        return List.copyOf(stocks);
    }
}
