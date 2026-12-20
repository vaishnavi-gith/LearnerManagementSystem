package com.example.library.service;

import com.example.library.model.Book;
import com.example.library.model.Patron;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface RecommendationStrategy {
    List<Book> recommend(Patron patron, Collection<Book> catalog, Set<String> availableIsbns, int limit);
}
