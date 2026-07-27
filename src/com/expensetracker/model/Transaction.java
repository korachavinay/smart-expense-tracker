package com.expensetracker.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Immutable value object representing a single financial transaction.
 */
public final class Transaction {

    private final String id;
    private final String description;
    private final double amount;
    private final String category;
    private final LocalDate date;

    public Transaction(String id, String description, double amount, String category, LocalDate date) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.description = Objects.requireNonNull(description, "description must not be null");
        this.amount = amount;
        this.category = Objects.requireNonNull(category, "category must not be null");
        this.date = Objects.requireNonNull(date, "date must not be null");
    }

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public double getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public LocalDate getDate() {
        return date;
    }

    /** Serialises this transaction into a single CSV row. */
    public String toCSV() {
        String safeDescription = description.replace(",", ";");
        String safeCategory = category.replace(",", ";");
        return String.join(",", id, safeDescription, String.valueOf(amount), safeCategory, date.toString());
    }

    /** Parses a CSV row (produced by {@link #toCSV()}) back into a Transaction. */
    public static Transaction fromCSV(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length < 5) {
            throw new IllegalArgumentException("Malformed transaction record: " + line);
        }
        String id = parts[0];
        String description = parts[1];
        double amount = Double.parseDouble(parts[2]);
        String category = parts[3];
        LocalDate date = LocalDate.parse(parts[4]);
        return new Transaction(id, description, amount, category, date);
    }

    @Override
    public String toString() {
        return String.format("[%s] %-22s Rs.%-10.2f %-14s %s", id, description, amount, category, date);
    }
}
