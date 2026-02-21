package com.library.model;

import com.library.observer.PatronObserver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Patron extends Person implements PatronObserver {

    private final Set<String> preferredAuthors = new LinkedHashSet<>();
    private final List<Transaction> borrowingHistory = new ArrayList<>();

    public Patron(String id, String name, String email) {
        super(id, name, email);
    }

    public Set<String> getPreferredAuthors() {
        return Collections.unmodifiableSet(preferredAuthors);
    }

    public void updateProfile(String name, String email) {
        setName(name);
        setEmail(email);
    }

    public void addPreferredAuthor(String author) {
        preferredAuthors.add(Objects.requireNonNull(author, "author must not be null"));
    }

    public void addTransaction(Transaction transaction) {
        borrowingHistory.add(Objects.requireNonNull(transaction, "transaction must not be null"));
    }

    public List<Transaction> getBorrowingHistory() {
        return Collections.unmodifiableList(borrowingHistory);
    }

    @Override
    public void update(Book book) {
        System.out.println("Notification to " + getName() + " (" + getEmail() + "): book available - " + book.getTitle());
    }

    @Override
    public String toString() {
        return getId() + " | " + getName() + " | " + getEmail() + " | preferredAuthors=" + preferredAuthors;
    }
}
