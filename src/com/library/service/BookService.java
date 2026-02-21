package com.library.service;

import com.library.exception.BookNotFoundException;
import com.library.factory.BookFactory;
import com.library.model.Book;
import com.library.model.enums.BookStatus;
import com.library.repository.BookRepository;
import com.library.strategy.SearchStrategy;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class BookService {

    private static final Logger logger = Logger.getLogger(BookService.class.getName());

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public Book addBook(String title, String author, String isbn, int year) {
        Book book = BookFactory.create(title, author, isbn, year);
        repository.save(book);
        logger.info("Book added: " + book.getId());
        return book;
    }

    public void updateBook(String bookId, String title, String author, String isbn, int year) {
        Book book = getBook(bookId);
        book.updateDetails(title, author, isbn, year);
        repository.save(book);
        logger.info("Book updated: " + bookId);
    }

    public void removeBook(String bookId) {
        getBook(bookId);
        repository.delete(bookId);
        logger.info("Book removed: " + bookId);
    }

    public List<Book> searchBooks(SearchStrategy strategy, String keyword) {
        return strategy.search(repository.findAll(), keyword);
    }

    public Book getBook(String id) {
        return repository.findById(id).orElseThrow(() -> new BookNotFoundException("Book not found: " + id));
    }

    public List<Book> getAllBooks() {
        return repository.findAll();
    }

    public List<Book> getBooksByStatus(BookStatus status) {
        return repository.findAll().stream().filter(book -> book.getStatus() == status).collect(Collectors.toList());
    }

    public Map<BookStatus, Long> getInventorySummary() {
        Map<BookStatus, Long> summary = new EnumMap<>(BookStatus.class);
        for (BookStatus status : BookStatus.values()) {
            summary.put(status, 0L);
        }
        repository.findAll().forEach(book -> summary.put(book.getStatus(), summary.get(book.getStatus()) + 1));
        return summary;
    }
}
