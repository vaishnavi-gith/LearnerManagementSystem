package com.example.library.model;

public final class Book extends LibraryItem {
    private final String author;
    private final int publicationYear;

    public Book(String title, String author, String isbn, int publicationYear) {
        super(title, isbn);
        this.author = requireText(author, "author");
        if (publicationYear < 1) {
            throw new IllegalArgumentException("Publication year must be positive");
        }
        this.publicationYear = publicationYear;
    }

    public String getAuthor() {
        return author;
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    @Override
    public String getDescription() {
        return getTitle() + " by " + author + " (ISBN: " + getIsbn() + ")";
    }

    @Override
    public String toString() {
        return getDescription();
    }
}
