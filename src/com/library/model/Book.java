package com.library.model;

import com.library.model.enums.BookStatus;
import com.library.observer.BookObservable;
import com.library.observer.PatronObserver;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Book implements BookObservable {

    private final String id;
    private String title;
    private String author;
    private String isbn;
    private int publicationYear;
    private BookStatus status;
    private String branchId;

    private final Set<PatronObserver> observers = new HashSet<>();

    public Book(String id, String title, String author, String isbn, int publicationYear) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.title = Objects.requireNonNull(title, "title must not be null");
        this.author = Objects.requireNonNull(author, "author must not be null");
        this.isbn = Objects.requireNonNull(isbn, "isbn must not be null");
        this.publicationYear = publicationYear;
        this.status = BookStatus.AVAILABLE;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public BookStatus getStatus() {
        return status;
    }

    public String getBranchId() {
        return branchId;
    }

    public void updateDetails(String title, String author, String isbn, int publicationYear) {
        this.title = Objects.requireNonNull(title, "title must not be null");
        this.author = Objects.requireNonNull(author, "author must not be null");
        this.isbn = Objects.requireNonNull(isbn, "isbn must not be null");
        this.publicationYear = publicationYear;
    }

    public void setStatus(BookStatus status) {
        this.status = Objects.requireNonNull(status, "status must not be null");
        if (status == BookStatus.AVAILABLE) {
            notifyObservers();
        }
    }

    public void setBranchId(String branchId) {
        this.branchId = branchId;
    }

    @Override
    public void addObserver(PatronObserver observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(PatronObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (PatronObserver observer : observers) {
            observer.update(this);
        }
    }

    @Override
    public String toString() {
        return id + " | " + title + " | " + author + " | " + isbn + " | " + publicationYear
                + " | " + status + " | branch=" + (branchId == null ? "N/A" : branchId);
    }
}
