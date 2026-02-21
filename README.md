# Library Management System (LLD) - Java

A console-based Library Management System that demonstrates OOP, SOLID principles, and multiple design patterns.

## Features

### Core Requirements
- Book management
- Add, update, remove books
- Search books by title, author, or ISBN
- Patron management
- Add and update patrons
- Track borrowing history per patron
- Lending process
- Checkout and return books
- Inventory management
- Track available, borrowed, and reserved books

### Optional Extensions Implemented
- Multi-branch support
- Add branches
- Assign books to branches
- Transfer books between branches
- Reservation system
- Reserve checked-out books
- FIFO waiting list per book
- Patron notification when reserved copy becomes available
- Recommendation system
- Recommend available books using borrowing history + preferred authors

## Tech and Design Coverage
- Language: Java
- Data structures: `List`, `Set`, `Map`, `Deque`, `EnumMap`
- Logging: `java.util.logging.Logger` used in core services
- OOP used through encapsulation, abstraction, inheritance (`Person` -> `Patron`), composition, and polymorphism

## Design Patterns Used
- Strategy Pattern
  - `SearchStrategy` with implementations:
    - `TitleSearchStrategy`
    - `AuthorSearchStrategy`
    - `ISBNSearchStrategy`
  - `RecommendationStrategy` with implementation:
    - `SameAuthorRecommendation`
- Factory Pattern
  - `BookFactory` for creating `Book` entities with generated IDs
- Observer Pattern
  - `Book` as observable and `Patron` as observer for reservation notifications

## SOLID Mapping
- Single Responsibility Principle
  - Repositories manage storage only
  - Services manage business rules
  - Models hold domain state/behavior
- Open/Closed Principle
  - New search/recommendation behaviors can be added without modifying callers via strategies
- Liskov Substitution Principle
  - Concrete strategies are interchangeable through strategy interfaces
- Interface Segregation Principle
  - Focused interfaces (`SearchStrategy`, `RecommendationStrategy`, `BookObservable`, `PatronObserver`)
- Dependency Inversion Principle
  - High-level workflows in services depend on abstractions/contracts of behavior and repositories by injected dependencies

## Evaluation Mapping
- Correct implementation of required functionalities
  - Core: add/update/remove/search books, add/update patrons, checkout/return, inventory tracking
  - Optional: multi-branch transfer, reservation queue with notification, recommendations
- Proper application of OOP and SOLID
  - Layered package structure (`model`, `repository`, `service`, `strategy`)
  - Constructor-based dependency wiring and focused class responsibilities
- Appropriate use of design patterns
  - Strategy, Observer, Factory
- Code quality/readability/organization
  - Separated concerns with small, cohesive classes
  - Domain-specific exceptions for readable error paths
- Clarity and completeness of design documentation
  - README includes feature list, SOLID mapping, class diagram, and run/test instructions

## Class Diagram

```mermaid
classDiagram
    class Person {
      <<abstract>>
      -id : String
      -name : String
      -email : String
    }

    class Patron {
      -preferredAuthors : Set~String~
      -borrowingHistory : List~Transaction~
      +updateProfile(name, email)
      +addPreferredAuthor(author)
      +addTransaction(transaction)
      +update(book)
    }

    class Book {
      -id : String
      -title : String
      -author : String
      -isbn : String
      -publicationYear : int
      -status : BookStatus
      -branchId : String
      +updateDetails(...)
      +setStatus(status)
      +notifyObservers()
    }

    class Transaction {
      -transactionId : String
      -bookId : String
      -patronId : String
      -issueDate : LocalDate
      -returnDate : LocalDate
      +markReturned()
    }

    class Branch {
      -id : String
      -name : String
      -address : String
      -bookIds : Set~String~
      +addBook(bookId)
      +removeBook(bookId)
    }

    class BookStatus {
      <<enumeration>>
      AVAILABLE
      BORROWED
      RESERVED
    }

    class BookService
    class PatronService
    class LendingService
    class ReservationService
    class BranchService
    class RecommendationService

    class BookRepository
    class PatronRepository
    class TransactionRepository
    class BranchRepository

    class SearchStrategy {
      <<interface>>
      +search(books, keyword)
    }
    class TitleSearchStrategy
    class AuthorSearchStrategy
    class ISBNSearchStrategy

    class RecommendationStrategy {
      <<interface>>
      +recommend(patron, allBooks, allTransactions)
    }
    class SameAuthorRecommendation

    class BookFactory {
      +create(title, author, isbn, year)
    }
    class BookObservable {
      <<interface>>
    }
    class PatronObserver {
      <<interface>>
    }

    Patron --|> Person
    Book --> BookStatus
    Patron "1" --> "*" Transaction : borrowing history
    Branch "1" --> "*" Book : inventory (by ids)

    Book ..|> BookObservable
    Patron ..|> PatronObserver

    TitleSearchStrategy ..|> SearchStrategy
    AuthorSearchStrategy ..|> SearchStrategy
    ISBNSearchStrategy ..|> SearchStrategy
    SameAuthorRecommendation ..|> RecommendationStrategy

    BookService --> BookRepository
    BookService --> BookFactory
    PatronService --> PatronRepository
    LendingService --> BookRepository
    LendingService --> PatronRepository
    LendingService --> TransactionRepository
    LendingService --> ReservationService
    ReservationService --> BookRepository
    ReservationService --> PatronRepository
    BranchService --> BranchRepository
    BranchService --> BookRepository
    RecommendationService --> BookService
    RecommendationService --> TransactionRepository
```

## Core Flow

```mermaid
flowchart TD
    A["Patron searches book"] --> B["BookService.searchBooks(SearchStrategy)"]
    B --> C{"Book status?"}
    C -->|AVAILABLE| D["LendingService.checkout(bookId, patronId)"]
    C -->|BORROWED| E["ReservationService.reserveBook(bookId, patronId)"]
    D --> F["Create Transaction + set BORROWED"]
    F --> G["LendingService.returnBook(bookId)"]
    G --> H{"Waiting list exists?"}
    H -->|Yes| I["ReservationService.processReturn -> set RESERVED + notify next patron"]
    H -->|No| J["Set AVAILABLE"]
    I --> K["Reserved patron checkout"]
```

## Project Structure

## 📁 Project Structure

```text
LibraryManagementSystemLLD/
│
└── src/
    └── com/
        └── library/
            │
            ├── model/
            │   ├── Book.java
            │   ├── Patron.java
            │   ├── Transaction.java
            │   └── enums/
            │       └── BookStatus.java
            │
            ├── repository/
            │   ├── BookRepository.java
            │   ├── PatronRepository.java
            │   └── TransactionRepository.java
            │
            ├── service/
            │   ├── BookService.java
            │   ├── PatronService.java
            │   ├── LendingService.java
            │   └── RecommendationService.java
            │
            ├── strategy/
            │   ├── SearchStrategy.java
            │   ├── TitleSearchStrategy.java
            │   ├── AuthorSearchStrategy.java
            │   ├── ISBNSearchStrategy.java
            │   ├── RecommendationStrategy.java
            │   └── SameAuthorRecommendation.java
            │
            ├── observer/
            │   ├── BookObservable.java
            │   └── PatronObserver.java
            │
            ├── factory/
            │   └── BookFactory.java
            │
            ├── exception/
            │   ├── BookNotFoundException.java
            │   ├── BookNotAvailableException.java
            │   └── PatronNotFoundException.java
            │
            └── console/
                ├── LibraryConsoleApp.java
                └── MenuHandler.java
```
## Run

Compile:

```bash
javac -d out $(find src -name "*.java")
```

Run:

```bash
java -cp out com.library.console.LibraryConsoleApp
```

Run self-tests:

```bash
javac -d out $(find src -name "*.java")
java -ea -cp out com.library.test.LibrarySystemSelfTest
```

## Submission Notes
- Push code to a public GitHub repository
- Create a PR for submission
- Include this README in the repo root

## Final Submission Checklist
- Public GitHub repository link added in submission
- PR link added in submission
- Java source code included
- README included at repository root
- Class diagram present in README
