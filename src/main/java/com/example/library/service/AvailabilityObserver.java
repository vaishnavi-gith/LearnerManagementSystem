package com.example.library.service;

import com.example.library.model.Book;
import com.example.library.model.Patron;

@FunctionalInterface
public interface AvailabilityObserver {
    void onReservedBookAvailable(Book book, Patron patron);
}
