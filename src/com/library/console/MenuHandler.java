package com.library.console;

import com.library.model.Book;
import com.library.model.Patron;
import com.library.model.Transaction;
import com.library.model.enums.BookStatus;
import com.library.service.BookService;
import com.library.service.BranchService;
import com.library.service.LendingService;
import com.library.service.PatronService;
import com.library.service.RecommendationService;
import com.library.service.ReservationService;
import com.library.strategy.AuthorSearchStrategy;
import com.library.strategy.ISBNSearchStrategy;
import com.library.strategy.SameAuthorRecommendation;
import com.library.strategy.SearchStrategy;
import com.library.strategy.TitleSearchStrategy;

import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.logging.Logger;

public class MenuHandler {

    private static final Logger logger = Logger.getLogger(MenuHandler.class.getName());

    private final BookService bookService;
    private final PatronService patronService;
    private final LendingService lendingService;
    private final ReservationService reservationService;
    private final BranchService branchService;
    private final RecommendationService recommendationService;
    private final Scanner scanner = new Scanner(System.in);

    public MenuHandler(BookService bookService, PatronService patronService, LendingService lendingService, ReservationService reservationService, BranchService branchService, RecommendationService recommendationService) {
        this.bookService = bookService;
        this.patronService = patronService;
        this.lendingService = lendingService;
        this.reservationService = reservationService;
        this.branchService = branchService;
        this.recommendationService = recommendationService;
    }

    public void start() {
        while (true) {
            printMenu();

            try {
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1 -> addBook();
                    case 2 -> updateBook();
                    case 3 -> removeBook();
                    case 4 -> searchBook();
                    case 5 -> addPatron();
                    case 6 -> updatePatron();
                    case 7 -> addPreferredAuthor();
                    case 8 -> checkoutBook();
                    case 9 -> returnBook();
                    case 10 -> reserveBook();
                    case 11 -> addBranch();
                    case 12 -> assignBookToBranch();
                    case 13 -> transferBook();
                    case 14 -> showInventory();
                    case 15 -> showPatronHistory();
                    case 16 -> recommendBooks();
                    case 17 -> listBooks();
                    case 18 -> listPatrons();
                    case 19 -> listBranches();
                    case 0 -> exit();
                    default -> System.out.println("Invalid choice.");
                }

            } catch (Exception e) {
                logger.warning("Menu action failed: " + e.getMessage());
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("\n===== Library Menu =====");
        System.out.println("1. Add Book");
        System.out.println("2. Update Book");
        System.out.println("3. Remove Book");
        System.out.println("4. Search Book");
        System.out.println("5. Add Patron");
        System.out.println("6. Update Patron");
        System.out.println("7. Add Patron Preferred Author");
        System.out.println("8. Checkout Book");
        System.out.println("9. Return Book");
        System.out.println("10. Reserve Book");
        System.out.println("11. Add Branch");
        System.out.println("12. Assign Book To Branch");
        System.out.println("13. Transfer Book Between Branches");
        System.out.println("14. Show Inventory Summary");
        System.out.println("15. Show Patron Borrowing History");
        System.out.println("16. Recommend Books For Patron");
        System.out.println("17. List All Books");
        System.out.println("18. List All Patrons");
        System.out.println("19. List All Branches");
        System.out.println("0. Exit");
        System.out.print("Choose option: ");
    }

    private void addBook() {
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Author: ");
        String author = scanner.nextLine();
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine();
        System.out.print("Year: ");
        int year = Integer.parseInt(scanner.nextLine());

        Book book = bookService.addBook(title, author, isbn, year);
        System.out.println("Book added successfully. ID: " + book.getId());
    }

    private void updateBook() {
        System.out.print("Book ID: ");
        String bookId = scanner.nextLine();
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Author: ");
        String author = scanner.nextLine();
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine();
        System.out.print("Year: ");
        int year = Integer.parseInt(scanner.nextLine());

        bookService.updateBook(bookId, title, author, isbn, year);
        System.out.println("Book updated successfully.");
    }

    private void removeBook() {
        System.out.print("Book ID: ");
        String bookId = scanner.nextLine();

        bookService.removeBook(bookId);
        System.out.println("Book removed successfully.");
    }

    private void searchBook() {
        System.out.println("Search by: 1. Title  2. Author  3. ISBN");
        int searchChoice = Integer.parseInt(scanner.nextLine());

        SearchStrategy strategy = switch (searchChoice) {
            case 1 -> new TitleSearchStrategy();
            case 2 -> new AuthorSearchStrategy();
            case 3 -> new ISBNSearchStrategy();
            default -> throw new IllegalArgumentException("Invalid search option");
        };

        System.out.print("Enter keyword: ");
        String keyword = scanner.nextLine();

        List<Book> results = bookService.searchBooks(strategy, keyword);
        printBooks(results);
    }

    private void addPatron() {
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();

        Patron patron = patronService.addPatron(name, email);
        System.out.println("Patron added successfully. ID: " + patron.getId());
    }

    private void updatePatron() {
        System.out.print("Patron ID: ");
        String patronId = scanner.nextLine();
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();

        patronService.updatePatron(patronId, name, email);
        System.out.println("Patron updated successfully.");
    }

    private void addPreferredAuthor() {
        System.out.print("Patron ID: ");
        String patronId = scanner.nextLine();
        System.out.print("Author name: ");
        String author = scanner.nextLine();

        patronService.addPreferredAuthor(patronId, author);
        System.out.println("Preferred author added.");
    }

    private void checkoutBook() {
        System.out.print("Book ID: ");
        String bookId = scanner.nextLine();
        System.out.print("Patron ID: ");
        String patronId = scanner.nextLine();

        lendingService.checkout(bookId, patronId);
        System.out.println("Book checked out successfully.");
    }

    private void returnBook() {
        System.out.print("Book ID: ");
        String bookId = scanner.nextLine();

        lendingService.returnBook(bookId);
        System.out.println("Book returned successfully.");
    }

    private void reserveBook() {
        System.out.print("Book ID: ");
        String bookId = scanner.nextLine();
        System.out.print("Patron ID: ");
        String patronId = scanner.nextLine();

        reservationService.reserveBook(bookId, patronId);
        System.out.println("Reservation added successfully.");
    }

    private void addBranch() {
        System.out.print("Branch name: ");
        String name = scanner.nextLine();
        System.out.print("Address: ");
        String address = scanner.nextLine();

        var branch = branchService.addBranch(name, address);
        System.out.println("Branch added successfully. ID: " + branch.getId());
    }

    private void assignBookToBranch() {
        System.out.print("Branch ID: ");
        String branchId = scanner.nextLine();
        System.out.print("Book ID: ");
        String bookId = scanner.nextLine();

        branchService.addBookToBranch(branchId, bookId);
        System.out.println("Book assigned to branch.");
    }

    private void transferBook() {
        System.out.print("Book ID: ");
        String bookId = scanner.nextLine();
        System.out.print("Source Branch ID: ");
        String fromBranchId = scanner.nextLine();
        System.out.print("Target Branch ID: ");
        String toBranchId = scanner.nextLine();

        branchService.transferBook(bookId, fromBranchId, toBranchId);
        System.out.println("Book transferred successfully.");
    }

    private void showInventory() {
        Map<BookStatus, Long> summary = bookService.getInventorySummary();
        System.out.println("Inventory Summary:");
        summary.forEach((status, count) -> System.out.println(status + " = " + count));
    }

    private void showPatronHistory() {
        System.out.print("Patron ID: ");
        String patronId = scanner.nextLine();

        List<Transaction> history = patronService.getBorrowingHistory(patronId);
        if (history.isEmpty()) {
            System.out.println("No borrowing history found.");
            return;
        }

        history.forEach(System.out::println);
    }

    private void recommendBooks() {
        System.out.print("Patron ID: ");
        String patronId = scanner.nextLine();

        Patron patron = patronService.getPatron(patronId);
        List<Book> recommendations = recommendationService.recommend(patron, new SameAuthorRecommendation());
        if (recommendations.isEmpty()) {
            System.out.println("No recommendations available yet.");
            return;
        }

        printBooks(recommendations);
    }

    private void listBooks() {
        printBooks(bookService.getAllBooks());
    }

    private void listPatrons() {
        List<Patron> patrons = patronService.getAllPatrons();
        if (patrons.isEmpty()) {
            System.out.println("No patrons found.");
            return;
        }
        patrons.forEach(System.out::println);
    }

    private void listBranches() {
        var branches = branchService.getAllBranches();
        if (branches.isEmpty()) {
            System.out.println("No branches found.");
            return;
        }
        branches.forEach(System.out::println);
    }

    private void printBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("No books found.");
            return;
        }

        books.forEach(System.out::println);
    }

    private void exit() {
        System.out.println("Exiting...");
        System.exit(0);
    }
}
