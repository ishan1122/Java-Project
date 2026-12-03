package dev.ishan.spendwise.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;

public record Transaction(String id, LocalDate date, String description, String category,
                          TransactionType type, BigDecimal amount) {
    public Transaction {
        id = (id == null || id.isBlank()) ? UUID.randomUUID().toString() : id.trim();
        if (date == null || type == null || amount == null) throw new IllegalArgumentException("Date, type and amount are required.");
        if (description == null || description.isBlank()) throw new IllegalArgumentException("Description cannot be blank.");
        if (category == null || category.isBlank()) throw new IllegalArgumentException("Category cannot be blank.");
        if (amount.signum() <= 0) throw new IllegalArgumentException("Amount must be greater than zero.");
        description = description.trim();
        category = category.trim();
        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }
    public static Transaction create(LocalDate date, String description, String category, TransactionType type, BigDecimal amount) {
        return new Transaction(null, date, description, category, type, amount);
    }
}
