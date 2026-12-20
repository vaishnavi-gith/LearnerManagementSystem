# Library Management System

A Java 17 in-memory library management system demonstrating object-oriented design, SOLID-oriented separation of responsibilities, and common design patterns. No database or external service is required.

## Features

- Add, update, remove, and search books by title, author, or ISBN.
- Register patrons, update their details, and view their borrowing history.
- Check books out and return them while tracking availability and loan dates.
- Queue reservations for checked-out books; reserved patrons are notified when a book is returned, and only the next patron in line may check it out.
- Recommend available books by authors in a patron's borrowing history.
- Log operational events and invalid operations with `java.util.logging`.

## Design

- **Encapsulation and abstraction:** domain state is private; `Library` exposes operations rather than its mutable collections.
- **Single responsibility:** `Book`, `Patron`, and `Loan` model domain state; `Library` coordinates workflows; notification and recommendation behavior are separate interfaces/implementations.
- **Open/closed and dependency inversion:** `Library` accepts a `RecommendationStrategy`, and availability notifications use the `AvailabilityObserver` interface.
- **Observer pattern:** `AvailabilityObserver` subscribers receive a callback when a returned book is ready for its next reserving patron. `LoggingAvailabilityObserver` is a ready-to-register notification implementation.
- **Strategy pattern:** `RecommendationStrategy` allows recommendation algorithms to be swapped without changing `Library`; `HistoryBasedRecommendationStrategy` uses past authors.
- **Collections:** maps index books, patrons, and active loans; per-book FIFO queues hold reservations; lists expose search results and borrowing history.

## Class diagram

```mermaid
classDiagram
    class Book {
        -String author
        -int publicationYear
    }
    class LibraryItem {
        <<abstract>>
        -String title
        -String isbn
        +getDescription() String
    }
    class Patron {
        -String id
        -String name
        -String email
        -List~Loan~ borrowingHistory
    }
    class Loan {
        -Book book
        -String patronId
        -LocalDate checkoutDate
        -LocalDate returnDate
    }
    class Library {
        -Map books
        -Map patrons
        -Map activeLoans
        -Map reservations
        -RecommendationStrategy recommendationStrategy
        +addBook(Book)
        +checkoutBook(String, String) Loan
        +returnBook(String) Loan
        +reserveBook(String, String)
        +recommendBooks(String, int) List~Book~
    }
    class RecommendationStrategy {
        <<interface>>
        +recommend(Patron, Collection, Set, int) List~Book~
    }
    class HistoryBasedRecommendationStrategy
    class AvailabilityObserver {
        <<interface>>
        +onReservedBookAvailable(Book, Patron)
    }
    class LoggingAvailabilityObserver

    LibraryItem <|-- Book
    Patron "1" o-- "0..*" Loan : history
    Loan --> Book
    Library "1" o-- "0..*" Book : catalog
    Library "1" o-- "0..*" Patron : members
    Library --> RecommendationStrategy : uses
    RecommendationStrategy <|.. HistoryBasedRecommendationStrategy
    Library --> AvailabilityObserver : notifies
    AvailabilityObserver <|.. LoggingAvailabilityObserver
```

## Build and test

Requires JDK 17 or newer and Maven.

```sh
mvn test
```

Run the sample workflow with:

```sh
mvn compile
java -cp target/classes com.example.library.Main
```

The project is intentionally in-memory; its contents reset when the application exits.
