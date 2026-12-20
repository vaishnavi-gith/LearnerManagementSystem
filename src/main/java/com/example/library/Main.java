package com.example.library;

import com.example.library.model.Book;
import com.example.library.model.Patron;
import com.example.library.service.Library;
import com.example.library.service.LoggingAvailabilityObserver;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        Library library = new Library();
        library.addAvailabilityObserver(new LoggingAvailabilityObserver());

        Book book = new Book("The Pragmatic Programmer", "David Thomas and Andrew Hunt",
                "978-0135957059", 2019);
        Patron patron = new Patron("P-1001", "Sam Reader", "sam@example.com");
        library.addBook(book);
        library.addPatron(patron);

        library.checkoutBook(book.getIsbn(), patron.getId());
        library.returnBook(book.getIsbn());
        System.out.println("Borrowing history: " + library.getBorrowingHistory(patron.getId()).size()
                + " loan(s)");
    }
}
