package com.example.library.service;

import com.example.library.model.Book;
import com.example.library.model.Loan;
import com.example.library.model.Patron;

import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public final class Library {
    private static final Logger LOGGER = Logger.getLogger(Library.class.getName());

    private final Map<String, Book> books = new LinkedHashMap<>();
    private final Map<String, Patron> patrons = new LinkedHashMap<>();
    private final Map<String, Loan> activeLoans = new HashMap<>();
    private final Map<String, Deque<String>> reservations = new HashMap<>();
    private final List<AvailabilityObserver> availabilityObservers = new CopyOnWriteArrayList<>();
    private final RecommendationStrategy recommendationStrategy;

    public Library() {
        this(new HistoryBasedRecommendationStrategy());
    }

    public Library(RecommendationStrategy recommendationStrategy) {
        this.recommendationStrategy = Objects.requireNonNull(
                recommendationStrategy, "recommendationStrategy must not be null");
    }

    public void addBook(Book book) {
        Objects.requireNonNull(book, "book must not be null");
        if (books.putIfAbsent(book.getIsbn(), book) != null) {
            LOGGER.warning(() -> "Cannot add duplicate ISBN: " + book.getIsbn());
            throw new IllegalArgumentException("A book with ISBN " + book.getIsbn() + " already exists");
        }
        LOGGER.info(() -> "Added book: " + book);
    }

    public void removeBook(String isbn) {
        String key = Book.normalizeIsbn(isbn);
        requireBook(key);
        if (activeLoans.containsKey(key) || reservations.containsKey(key)) {
            LOGGER.warning(() -> "Cannot remove checked-out or reserved book: " + key);
            throw new IllegalStateException("Cannot remove a checked-out or reserved book");
        }
        books.remove(key);
        LOGGER.info(() -> "Removed book with ISBN: " + key);
    }

    public void updateBook(String isbn, Book updatedBook) {
        String key = Book.normalizeIsbn(isbn);
        requireBook(key);
        Objects.requireNonNull(updatedBook, "updatedBook must not be null");
        if (!key.equals(updatedBook.getIsbn())) {
            throw new IllegalArgumentException("Updated book must retain the same ISBN");
        }
        books.put(key, updatedBook);
        LOGGER.info(() -> "Updated book with ISBN: " + key);
    }

    public List<Book> searchByTitle(String title) {
        return search(title, Book::getTitle);
    }

    public List<Book> searchByAuthor(String author) {
        return search(author, Book::getAuthor);
    }

    public Book searchByIsbn(String isbn) {
        return books.get(Book.normalizeIsbn(isbn));
    }

    public Collection<Book> getBooks() {
        return List.copyOf(books.values());
    }

    public void addPatron(Patron patron) {
        Objects.requireNonNull(patron, "patron must not be null");
        if (patrons.putIfAbsent(patron.getId(), patron) != null) {
            LOGGER.warning(() -> "Cannot add duplicate patron id: " + patron.getId());
            throw new IllegalArgumentException("A patron with id " + patron.getId() + " already exists");
        }
        LOGGER.info(() -> "Added patron: " + patron.getId());
    }

    public void updatePatron(String patronId, String name, String email) {
        requirePatron(patronId).updateDetails(name, email);
        LOGGER.info(() -> "Updated patron: " + patronId);
    }

    public Patron getPatron(String patronId) {
        return requirePatron(patronId);
    }

    public Loan checkoutBook(String isbn, String patronId) {
        String key = Book.normalizeIsbn(isbn);
        Book book = requireBook(key);
        Patron patron = requirePatron(patronId);
        if (activeLoans.containsKey(key)) {
            LOGGER.warning(() -> "Cannot check out unavailable book: " + key);
            throw new IllegalStateException("Book is already checked out");
        }

        Deque<String> queue = reservations.get(key);
        if (queue != null && !queue.isEmpty() && !queue.peekFirst().equals(patronId)) {
            LOGGER.warning(() -> "Checkout denied because book is reserved: " + key);
            throw new IllegalStateException("Book is reserved for another patron");
        }

        Loan loan = new Loan(book, patronId, LocalDate.now());
        activeLoans.put(key, loan);
        patron.recordLoan(loan);
        if (queue != null) {
            queue.removeFirst();
            if (queue.isEmpty()) {
                reservations.remove(key);
            }
        }
        LOGGER.info(() -> "Checked out " + key + " to patron " + patronId);
        return loan;
    }

    public Loan returnBook(String isbn) {
        String key = Book.normalizeIsbn(isbn);
        Loan loan = activeLoans.get(key);
        if (loan == null) {
            LOGGER.warning(() -> "Cannot return book that is not checked out: " + key);
            throw new IllegalStateException("Book is not currently checked out");
        }
        loan.markReturned(LocalDate.now());
        activeLoans.remove(key);
        LOGGER.info(() -> "Returned book with ISBN: " + key);

        Deque<String> queue = reservations.get(key);
        if (queue != null && !queue.isEmpty()) {
            Patron reservedPatron = requirePatron(queue.peekFirst());
            Book book = books.get(key);
            for (AvailabilityObserver observer : availabilityObservers) {
                observer.onReservedBookAvailable(book, reservedPatron);
            }
        }
        return loan;
    }

    public boolean isAvailable(String isbn) {
        String key = Book.normalizeIsbn(isbn);
        requireBook(key);
        return !activeLoans.containsKey(key);
    }

    public List<Loan> getBorrowingHistory(String patronId) {
        return requirePatron(patronId).getBorrowingHistory();
    }

    public void reserveBook(String isbn, String patronId) {
        String key = Book.normalizeIsbn(isbn);
        requireBook(key);
        requirePatron(patronId);
        if (!activeLoans.containsKey(key)) {
            throw new IllegalStateException("Only a checked-out book can be reserved");
        }
        if (activeLoans.get(key).getPatronId().equals(patronId)) {
            throw new IllegalArgumentException("A patron cannot reserve a book they currently have");
        }
        Deque<String> queue = reservations.computeIfAbsent(key, ignored -> new ArrayDeque<>());
        if (queue.contains(patronId)) {
            throw new IllegalArgumentException("Patron has already reserved this book");
        }
        queue.addLast(patronId);
        LOGGER.info(() -> "Patron " + patronId + " reserved book " + key);
    }

    public boolean cancelReservation(String isbn, String patronId) {
        String key = Book.normalizeIsbn(isbn);
        Deque<String> queue = reservations.get(key);
        if (queue == null || !queue.remove(patronId)) {
            return false;
        }
        if (queue.isEmpty()) {
            reservations.remove(key);
        }
        LOGGER.info(() -> "Patron " + patronId + " cancelled reservation for " + key);
        return true;
    }

    public void addAvailabilityObserver(AvailabilityObserver observer) {
        availabilityObservers.add(Objects.requireNonNull(observer, "observer must not be null"));
    }

    public void removeAvailabilityObserver(AvailabilityObserver observer) {
        availabilityObservers.remove(observer);
    }

    public List<Book> recommendBooks(String patronId, int limit) {
        Set<String> availableIsbns = books.keySet().stream()
                .filter(isbn -> !activeLoans.containsKey(isbn))
                .filter(isbn -> !reservations.containsKey(isbn))
                .collect(Collectors.toSet());
        return recommendationStrategy.recommend(
                requirePatron(patronId), new ArrayList<>(books.values()), availableIsbns, limit);
    }

    private List<Book> search(String query, java.util.function.Function<Book, String> field) {
        Objects.requireNonNull(query, "query must not be null");
        String normalized = query.trim().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Search query must not be blank");
        }
        return books.values().stream()
                .filter(book -> field.apply(book).toLowerCase(Locale.ROOT).contains(normalized))
                .toList();
    }

    private Book requireBook(String isbn) {
        Book book = books.get(isbn);
        if (book == null) {
            LOGGER.log(Level.WARNING, "Book not found: {0}", isbn);
            throw new IllegalArgumentException("No book found with ISBN " + isbn);
        }
        return book;
    }

    private Patron requirePatron(String patronId) {
        Objects.requireNonNull(patronId, "patronId must not be null");
        Patron patron = patrons.get(patronId);
        if (patron == null) {
            LOGGER.log(Level.WARNING, "Patron not found: {0}", patronId);
            throw new IllegalArgumentException("No patron found with id " + patronId);
        }
        return patron;
    }
}
