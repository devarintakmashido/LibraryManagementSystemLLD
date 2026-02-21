package com.library.strategy;

import com.library.model.Book;
import com.library.model.Patron;
import com.library.model.Transaction;
import com.library.model.enums.BookStatus;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class SameAuthorRecommendation implements RecommendationStrategy {

    @Override
    public List<Book> recommend(Patron patron, List<Book> allBooks, List<Transaction> allTransactions) {
        Set<String> borrowedBookIds = allTransactions.stream()
                .filter(transaction -> transaction.getPatronId().equals(patron.getId()))
                .map(Transaction::getBookId)
                .collect(Collectors.toSet());

        Set<String> preferredAuthors = patron.getPreferredAuthors().stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        Set<String> authorsFromHistory = allBooks.stream()
                .filter(book -> borrowedBookIds.contains(book.getId()))
                .map(book -> book.getAuthor().toLowerCase())
                .collect(Collectors.toSet());

        Set<String> candidateAuthors = authorsFromHistory.stream().collect(Collectors.toSet());
        candidateAuthors.addAll(preferredAuthors);

        return allBooks.stream()
                .filter(book -> !borrowedBookIds.contains(book.getId()))
                .filter(book -> book.getStatus() == BookStatus.AVAILABLE)
                .filter(book -> candidateAuthors.contains(book.getAuthor().toLowerCase()))
                .sorted(Comparator.comparingInt(Book::getPublicationYear).reversed())
                .toList();
    }
}
