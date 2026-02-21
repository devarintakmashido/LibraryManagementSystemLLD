package com.library.strategy;

import com.library.model.Book;
import com.library.model.Patron;
import com.library.model.Transaction;

import java.util.List;

public interface RecommendationStrategy {
    List<Book> recommend(Patron patron, List<Book> allBooks, List<Transaction> allTransactions);
}
