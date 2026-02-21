package com.library.service;

import com.library.model.Book;
import com.library.model.Patron;
import com.library.repository.TransactionRepository;
import com.library.strategy.RecommendationStrategy;

import java.util.List;

public class RecommendationService {

    private final BookService bookService;
    private final TransactionRepository transactionRepository;

    public RecommendationService(BookService bookService, TransactionRepository transactionRepository) {
        this.bookService = bookService;
        this.transactionRepository = transactionRepository;
    }

    public List<Book> recommend(Patron patron, RecommendationStrategy strategy) {
        return strategy.recommend(patron, bookService.getAllBooks(), transactionRepository.findAll());
    }
}
