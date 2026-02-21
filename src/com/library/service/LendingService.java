package com.library.service;

import com.library.exception.BookNotAvailableException;
import com.library.exception.BookNotFoundException;
import com.library.exception.PatronNotFoundException;
import com.library.model.Book;
import com.library.model.Patron;
import com.library.model.Transaction;
import com.library.model.enums.BookStatus;
import com.library.repository.BookRepository;
import com.library.repository.PatronRepository;
import com.library.repository.TransactionRepository;

import java.time.LocalDate;
import java.util.UUID;
import java.util.logging.Logger;

public class LendingService {

    private static final Logger logger = Logger.getLogger(LendingService.class.getName());

    private final BookRepository bookRepo;
    private final PatronRepository patronRepo;
    private final TransactionRepository transactionRepo;
    private final ReservationService reservationService;

    public LendingService(BookRepository bookRepo,
                          PatronRepository patronRepo,
                          TransactionRepository transactionRepo,
                          ReservationService reservationService) {
        this.bookRepo = bookRepo;
        this.patronRepo = patronRepo;
        this.transactionRepo = transactionRepo;
        this.reservationService = reservationService;
    }

    public void checkout(String bookId, String patronId) {
        Book book = bookRepo.findById(bookId).orElseThrow(() -> new BookNotFoundException("Book not found: " + bookId));
        Patron patron = patronRepo.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException("Patron not found: " + patronId));

        boolean canCheckoutAvailable = book.getStatus() == BookStatus.AVAILABLE;
        boolean canCheckoutReserved = book.getStatus() == BookStatus.RESERVED
                && reservationService != null
                && reservationService.isReservedForPatron(bookId, patronId);

        if (!canCheckoutAvailable && !canCheckoutReserved) {
            throw new BookNotAvailableException("Book not available for checkout");
        }

        if (canCheckoutReserved && reservationService != null) {
            reservationService.claimReservation(bookId, patronId);
        }

        book.setStatus(BookStatus.BORROWED);

        Transaction transaction = new Transaction(UUID.randomUUID().toString(), bookId, patronId, LocalDate.now());
        transactionRepo.save(transaction);
        patron.addTransaction(transaction);

        logger.info("Checkout successful: book=" + bookId + ", patron=" + patronId);
    }

    public void returnBook(String bookId) {
        Book book = bookRepo.findById(bookId).orElseThrow(() -> new BookNotFoundException("Book not found: " + bookId));

        if (book.getStatus() != BookStatus.BORROWED) {
            throw new BookNotAvailableException("Book is not currently borrowed");
        }

        Transaction activeTransaction = transactionRepo.findActiveByBookId(bookId)
                .orElseThrow(() -> new RuntimeException("No active transaction found for book: " + bookId));

        activeTransaction.markReturned();

        if (reservationService != null) {
            reservationService.processReturn(bookId);
        } else {
            book.setStatus(BookStatus.AVAILABLE);
        }

        logger.info("Return successful: book=" + bookId);
    }
}
