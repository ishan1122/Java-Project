package dev.ishan.spendwise.repository;

import dev.ishan.spendwise.model.Budget;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class CsvBudgetRepository implements BudgetRepository {
    private final Path file;
    public CsvBudgetRepository(Path file) { this.file = file; }
    public List<Budget> findAll() throws IOException {
        if (Files.notExists(file)) return new ArrayList<>();
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        List<Budget> result = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).isBlank()) continue;
            String[] parts = lines.get(i).split(",", 2);
            if (parts.length != 2) throw new IOException("Invalid budget on line " + (i + 1));
            try { result.add(new Budget(parts[0], new BigDecimal(parts[1]))); }
            catch (RuntimeException ex) { throw new IOException("Invalid budget on line " + (i + 1), ex); }
        }
        return result;
    }
    public void save(Budget budget) throws IOException {
        List<Budget> all = findAll();
        all.removeIf(b -> b.category().equalsIgnoreCase(budget.category()));
        all.add(budget);
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        List<String> lines = new ArrayList<>(); lines.add("category,monthly_limit");
        all.forEach(b -> lines.add(b.category().replace(",", " ") + "," + b.monthlyLimit().toPlainString()));
        Files.write(file, lines, StandardCharsets.UTF_8);
    }
}
