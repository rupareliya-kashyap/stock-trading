package com.stocktrading.services;

import com.stocktrading.models.Transaction;
import com.stocktrading.repository.TransactionRepository;

import java.util.List;
import java.util.UUID;

public class TransactionService {
    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public Transaction recordTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    public List<Transaction> getTransactionsByUserId(UUID userId) {
        return transactionRepository.findByUserId(userId);
    }

    public void persist() {
        transactionRepository.persist();
    }
}
