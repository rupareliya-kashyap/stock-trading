package com.stocktrading.repository.impl;

import com.stocktrading.models.Transaction;
import com.stocktrading.repository.TransactionRepository;
import com.stocktrading.repository.storage.TransactionStorage;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class InMemoryTransactionRepository implements TransactionRepository {
    private final List<Transaction> transactions = new ArrayList<>();
    private final TransactionStorage transactionStorage;

    public InMemoryTransactionRepository(TransactionStorage transactionStorage) {
        this.transactionStorage = transactionStorage;
        if (this.transactionStorage != null) {
            transactions.addAll(this.transactionStorage.loadAll());
        }
    }

    @Override
    public Transaction save(Transaction transaction) {
        transactions.add(transaction);
        return transaction;
    }

    @Override
    public List<Transaction> findByUserId(UUID userId) {
        return transactions.stream()
                .filter(tx -> tx.userId().equals(userId))
                .toList();
    }

    @Override
    public void persist() {
        if (transactionStorage != null) {
            transactionStorage.saveAll(transactions);
        }
    }
}
