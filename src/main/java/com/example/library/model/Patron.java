package com.example.library.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Patron {
    private final String id;
    private String name;
    private String email;
    private final List<Loan> borrowingHistory = new ArrayList<>();

    public Patron(String id, String name, String email) {
        this.id = requireText(id, "patron id");
        updateDetails(name, email);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public List<Loan> getBorrowingHistory() {
        return List.copyOf(borrowingHistory);
    }

    public void updateDetails(String name, String email) {
        String validatedName = requireText(name, "name");
        String validatedEmail = requireText(email, "email");
        this.name = validatedName;
        this.email = validatedEmail;
    }

    public void recordLoan(Loan loan) {
        borrowingHistory.add(Objects.requireNonNull(loan, "loan must not be null"));
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " must not be null");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return trimmed;
    }
}
