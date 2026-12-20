package com.example.library.service;

import com.example.library.model.Book;
import com.example.library.model.Loan;
import com.example.library.model.Patron;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibraryTest {
    private Library library;
    private Book firstBook;
    private Patron patron;

    @BeforeEach
    void setUp() {
        library = new Library();
        firstBook = new Book("Clean Code", "Robert Martin", "978-0132350884", 2008);
        patron = new Patron("P-1", "Ada Lovelace", "ada@example.com");
        library.addBook(firstBook);
        library.addBook(new Book("The Clean Coder", "Robert Martin", "9780137081073", 2011));
        library.addPatron(patron);
    }

    @Test
    void searchesUpdatesAndRemovesBooks() {
        assertEquals(2, library.searchByAuthor("martin").size());
        assertEquals(firstBook, library.searchByIsbn("9780132350884"));

        Book updated = new Book("Clean Code: Revised", "Robert Martin", firstBook.getIsbn(), 2008);
        library.updateBook(firstBook.getIsbn(), updated);
        assertEquals("Clean Code: Revised", library.searchByTitle("revised").get(0).getTitle());

        library.removeBook(updated.getIsbn());
        assertEquals(1, library.getBooks().size());
    }

    @Test
    void checkoutAndReturnTrackHistoryAndAvailability() {
        Loan loan = library.checkoutBook(firstBook.getIsbn(), patron.getId());
        assertFalse(library.isAvailable(firstBook.getIsbn()));
        assertEquals(1, library.getBorrowingHistory(patron.getId()).size());
        assertThrows(IllegalStateException.class,
                () -> library.checkoutBook(firstBook.getIsbn(), patron.getId()));

        library.returnBook(firstBook.getIsbn());
        assertTrue(library.isAvailable(firstBook.getIsbn()));
        assertFalse(loan.isActive());
        assertEquals(1, library.getBorrowingHistory(patron.getId()).size());
    }

    @Test
    void notifiesReservedPatronAndRestrictsCheckoutToThem() {
        Patron secondPatron = new Patron("P-2", "Grace Hopper", "grace@example.com");
        library.addPatron(secondPatron);
        library.checkoutBook(firstBook.getIsbn(), patron.getId());
        library.reserveBook(firstBook.getIsbn(), secondPatron.getId());
        List<String> notifications = new ArrayList<>();
        library.addAvailabilityObserver((book, notifiedPatron) ->
                notifications.add(book.getIsbn() + ":" + notifiedPatron.getId()));

        library.returnBook(firstBook.getIsbn());

        assertEquals(List.of(firstBook.getIsbn() + ":P-2"), notifications);
        assertThrows(IllegalStateException.class,
                () -> library.checkoutBook(firstBook.getIsbn(), patron.getId()));
        library.checkoutBook(firstBook.getIsbn(), secondPatron.getId());
    }

    @Test
    void recommendsAvailableBooksByPreviouslyBorrowedAuthors() {
        library.checkoutBook(firstBook.getIsbn(), patron.getId());
        library.returnBook(firstBook.getIsbn());

        assertEquals("The Clean Coder", library.recommendBooks(patron.getId(), 1).get(0).getTitle());
        assertTrue(library.recommendBooks(patron.getId(), 0).isEmpty());
    }
}
