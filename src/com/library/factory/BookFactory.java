package com.library.factory;

import com.library.model.Book;

import java.util.UUID;

public class BookFactory {

    public static Book create(String title, String author, String isbn, int year) {
        return new Book(UUID.randomUUID().toString(), title, author, isbn, year);
    }
}