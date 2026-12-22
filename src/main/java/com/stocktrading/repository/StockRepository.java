package com.stocktrading.repository;

import com.stocktrading.models.Stock;

import java.util.List;

public interface StockRepository {
    void addStock(Stock stock);

    List<Stock> getStockList();
}
