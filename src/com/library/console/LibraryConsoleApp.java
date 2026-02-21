package com.library.console;

import com.library.repository.BookRepository;
import com.library.repository.BranchRepository;
import com.library.repository.PatronRepository;
import com.library.repository.TransactionRepository;
import com.library.service.BookService;
import com.library.service.BranchService;
import com.library.service.LendingService;
import com.library.service.PatronService;
import com.library.service.RecommendationService;
import com.library.service.ReservationService;

public class LibraryConsoleApp {

    public static void main(String[] args) {
        BookRepository bookRepository = new BookRepository();
        PatronRepository patronRepository = new PatronRepository();
        TransactionRepository transactionRepository = new TransactionRepository();
        BranchRepository branchRepository = new BranchRepository();

        BookService bookService = new BookService(bookRepository);
        PatronService patronService = new PatronService(patronRepository);
        ReservationService reservationService = new ReservationService(bookRepository, patronRepository);
        LendingService lendingService = new LendingService(bookRepository, patronRepository, transactionRepository, reservationService);
        BranchService branchService = new BranchService(branchRepository, bookRepository);
        RecommendationService recommendationService = new RecommendationService(bookService, transactionRepository);

        MenuHandler menuHandler = new MenuHandler(bookService, patronService, lendingService, reservationService, branchService, recommendationService);
        menuHandler.start();
    }
}
