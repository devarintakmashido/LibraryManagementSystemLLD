package com.library.repository;

import com.library.model.Book;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BookRepository {

    private final Map<String, Book> books = new HashMap<>();

    public void save(Book book) {
        books.put(book.getId(), book);
    }

    public Optional<Book> findById(String id) {
        return Optional.ofNullable(books.get(id));
    }

    public Optional<Book> findByIsbn(String isbn) {
        return books.values().stream().filter(book -> book.getIsbn().equalsIgnoreCase(isbn)).findFirst();
    }

    public List<Book> findAll() {
        return new ArrayList<>(books.values());
    }

    public boolean existsById(String id) {
        return books.containsKey(id);
    }

    public void delete(String id) {
        books.remove(id);
    }
}
