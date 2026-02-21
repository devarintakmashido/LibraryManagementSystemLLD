package com.library.repository;

import com.library.model.Transaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TransactionRepository {

    private final Map<String, Transaction> transactions = new HashMap<>();

    public void save(Transaction transaction) {
        transactions.put(transaction.getTransactionId(), transaction);
    }

    public List<Transaction> findAll() {
        return new ArrayList<>(transactions.values());
    }

    public Optional<Transaction> findActiveByBookId(String bookId) {
        return transactions.values()
                .stream()
                .filter(transaction -> transaction.getBookId().equals(bookId))
                .filter(transaction -> transaction.getReturnDate() == null)
                .findFirst();
    }
}
