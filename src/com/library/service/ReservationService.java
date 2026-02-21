package com.library.service;

import com.library.exception.BookNotAvailableException;
import com.library.exception.BookNotFoundException;
import com.library.exception.PatronNotFoundException;
import com.library.model.Book;
import com.library.model.Patron;
import com.library.model.enums.BookStatus;
import com.library.repository.BookRepository;
import com.library.repository.PatronRepository;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class ReservationService {

    private static final Logger logger = Logger.getLogger(ReservationService.class.getName());

    private final BookRepository bookRepository;
    private final PatronRepository patronRepository;
    private final Map<String, Deque<String>> waitingListsByBookId = new HashMap<>();
    private final Map<String, String> activeReservationByBookId = new HashMap<>();

    public ReservationService(BookRepository bookRepository, PatronRepository patronRepository) {
        this.bookRepository = bookRepository;
        this.patronRepository = patronRepository;
    }

    public void reserveBook(String bookId, String patronId) {
        Book book = getBook(bookId);
        Patron patron = getPatron(patronId);

        if (book.getStatus() == BookStatus.AVAILABLE) {
            throw new BookNotAvailableException("Book is available. Checkout directly instead of reserving.");
        }

        if (patronId.equals(activeReservationByBookId.get(bookId))) {
            throw new IllegalStateException("Patron already has an active reservation for this book.");
        }

        Deque<String> waitingList = waitingListsByBookId.computeIfAbsent(bookId, key -> new ArrayDeque<>());
        if (waitingList.contains(patronId)) {
            throw new IllegalStateException("Patron already exists in waiting list for this book.");
        }

        waitingList.offerLast(patronId);
        book.addObserver(patron);
        logger.info("Book reserved: book=" + bookId + ", patron=" + patronId);
    }

    public void processReturn(String bookId) {
        Book book = getBook(bookId);

        Deque<String> waitingList = waitingListsByBookId.get(bookId);
        if (waitingList != null && !waitingList.isEmpty()) {
            String nextPatronId = waitingList.pollFirst();
            Patron nextPatron = getPatron(nextPatronId);

            activeReservationByBookId.put(bookId, nextPatronId);
            book.setStatus(BookStatus.RESERVED);

            nextPatron.update(book);
            book.removeObserver(nextPatron);

            logger.info("Reservation activated for returned book: book=" + bookId + ", patron=" + nextPatronId);
            return;
        }

        activeReservationByBookId.remove(bookId);
        book.setStatus(BookStatus.AVAILABLE);
        logger.info("No reservations. Book marked available: " + bookId);
    }

    public boolean isReservedForPatron(String bookId, String patronId) {
        return patronId.equals(activeReservationByBookId.get(bookId));
    }

    public void claimReservation(String bookId, String patronId) {
        if (!isReservedForPatron(bookId, patronId)) {
            throw new BookNotAvailableException("Book is reserved for another patron.");
        }

        activeReservationByBookId.remove(bookId);
        logger.info("Reservation claimed: book=" + bookId + ", patron=" + patronId);
    }

    public List<String> getWaitingList(String bookId) {
        Deque<String> waitingList = waitingListsByBookId.get(bookId);
        return waitingList == null ? List.of() : waitingList.stream().toList();
    }

    private Book getBook(String bookId) {
        return bookRepository.findById(bookId).orElseThrow(() -> new BookNotFoundException("Book not found: " + bookId));
    }

    private Patron getPatron(String patronId) {
        return patronRepository.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException("Patron not found: " + patronId));
    }
}
