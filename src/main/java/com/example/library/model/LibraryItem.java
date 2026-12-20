package com.example.library.model;

import java.util.Objects;

public abstract class LibraryItem {
    private final String title;
    private final String isbn;

    protected LibraryItem(String title, String isbn) {
        this.title = requireText(title, "title");
        this.isbn = normalizeIsbn(isbn);
    }

    public String getTitle() {
        return title;
    }

    public String getIsbn() {
        return isbn;
    }

    public abstract String getDescription();

    public static String normalizeIsbn(String isbn) {
        String normalized = requireText(isbn, "ISBN")
                .replace("-", "")
                .replaceAll("\\s+", "")
                .toUpperCase(java.util.Locale.ROOT);
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("ISBN must contain a letter or digit");
        }
        return normalized;
    }

    protected static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " must not be null");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return trimmed;
    }
}
