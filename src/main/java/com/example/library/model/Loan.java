package com.example.library.model;

import java.time.LocalDate;
import java.util.Objects;

public final class Loan {
    private final Book book;
    private final String patronId;
    private final LocalDate checkoutDate;
    private LocalDate returnDate;

    public Loan(Book book, String patronId, LocalDate checkoutDate) {
        this.book = Objects.requireNonNull(book, "book must not be null");
        this.patronId = Objects.requireNonNull(patronId, "patronId must not be null");
        this.checkoutDate = Objects.requireNonNull(checkoutDate, "checkoutDate must not be null");
    }

    public Book getBook() {
        return book;
    }

    public String getPatronId() {
        return patronId;
    }

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public boolean isActive() {
        return returnDate == null;
    }

    public void markReturned(LocalDate date) {
        Objects.requireNonNull(date, "date must not be null");
        if (!isActive()) {
            throw new IllegalStateException("Loan has already been returned");
        }
        if (date.isBefore(checkoutDate)) {
            throw new IllegalArgumentException("Return date cannot be before checkout date");
        }
        returnDate = date;
    }
}
