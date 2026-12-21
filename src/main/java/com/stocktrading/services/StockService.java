package com.stocktrading.services;

import com.stocktrading.models.Stock;

import java.util.ArrayList;
import java.util.List;

public class StockService {
    private List<Stock> stockList = new ArrayList<>();

    public boolean addStock(Stock stock) {
        for (Stock s : stockList) {
            if (s.getStockSymbol().equals(stock.getStockSymbol()) || s.getCompany().equals(stock.getCompany())) {
                throw new IllegalArgumentException("Stock already exists");
            }
        }
        stockList.add(stock);
        return true;
    }

    public List<Stock> getStockList() {
        return stockList;
    }
}
