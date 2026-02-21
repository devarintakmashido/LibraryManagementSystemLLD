package com.library.model;

import java.time.LocalDate;
import java.util.Objects;

public class Transaction {

    private final String transactionId;
    private final String bookId;
    private final String patronId;
    private final LocalDate issueDate;
    private LocalDate returnDate;

    public Transaction(String transactionId, String bookId, String patronId, LocalDate issueDate) {
        this.transactionId = Objects.requireNonNull(transactionId, "transactionId must not be null");
        this.bookId = Objects.requireNonNull(bookId, "bookId must not be null");
        this.patronId = Objects.requireNonNull(patronId, "patronId must not be null");
        this.issueDate = Objects.requireNonNull(issueDate, "issueDate must not be null");
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getBookId() {
        return bookId;
    }

    public String getPatronId() {
        return patronId;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void markReturned() {
        this.returnDate = LocalDate.now();
    }

    @Override
    public String toString() {
        return transactionId + " | book=" + bookId + " | patron=" + patronId
                + " | issued=" + issueDate + " | returned=" + (returnDate == null ? "N/A" : returnDate);
    }
}
