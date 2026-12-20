package com.example.library.service;

import com.example.library.model.Book;
import com.example.library.model.Patron;

import java.util.logging.Logger;

public final class LoggingAvailabilityObserver implements AvailabilityObserver {
    private static final Logger LOGGER = Logger.getLogger(LoggingAvailabilityObserver.class.getName());

    @Override
    public void onReservedBookAvailable(Book book, Patron patron) {
        LOGGER.info(() -> "Reserved book is available for patron " + patron.getId()
                + ": " + book.getTitle() + " (ISBN: " + book.getIsbn() + ")");
    }
}
