package com.example.library.service;

import com.example.library.model.Book;
import com.example.library.model.Loan;
import com.example.library.model.Patron;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class HistoryBasedRecommendationStrategy implements RecommendationStrategy {
    @Override
    public List<Book> recommend(Patron patron, Collection<Book> catalog, Set<String> availableIsbns, int limit) {
        if (limit <= 0) {
            return List.of();
        }

        Set<String> borrowedIsbns = new HashSet<>();
        Map<String, Integer> authorCounts = new HashMap<>();
        for (Loan loan : patron.getBorrowingHistory()) {
            borrowedIsbns.add(loan.getBook().getIsbn());
            authorCounts.merge(loan.getBook().getAuthor(), 1, Integer::sum);
        }

        Comparator<Book> ranking = Comparator
                .comparingInt((Book book) -> authorCounts.getOrDefault(book.getAuthor(), 0)).reversed()
                .thenComparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER);

        return catalog.stream()
                .filter(book -> availableIsbns.contains(book.getIsbn()))
                .filter(book -> !borrowedIsbns.contains(book.getIsbn()))
                .filter(book -> authorCounts.containsKey(book.getAuthor()))
                .sorted(ranking)
                .limit(limit)
                .toList();
    }
}
