package com.stocktrading.repository.storage;

import com.stocktrading.models.Transaction;

import java.util.Collection;
import java.util.List;

public interface TransactionStorage {
    List<Transaction> loadAll();

    void saveAll(Collection<Transaction> transactions);
}
