package com.library.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public class Branch {

    private final String id;
    private String name;
    private String address;
    private final Set<String> bookIds = new LinkedHashSet<>();

    public Branch(String id, String name, String address) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.address = Objects.requireNonNull(address, "address must not be null");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public Set<String> getBookIds() {
        return Collections.unmodifiableSet(bookIds);
    }

    public void updateDetails(String name, String address) {
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.address = Objects.requireNonNull(address, "address must not be null");
    }

    public void addBook(String bookId) {
        bookIds.add(Objects.requireNonNull(bookId, "bookId must not be null"));
    }

    public void removeBook(String bookId) {
        bookIds.remove(bookId);
    }

    public boolean hasBook(String bookId) {
        return bookIds.contains(bookId);
    }

    @Override
    public String toString() {
        return id + " | " + name + " | " + address + " | totalBooks=" + bookIds.size();
    }
}
