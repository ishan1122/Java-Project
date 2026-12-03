package dev.ishan.spendwise.repository;

import dev.ishan.spendwise.model.Transaction;
import dev.ishan.spendwise.model.TransactionType;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class CsvTransactionRepository implements TransactionRepository {
    private static final String HEADER = "id,date,description,category,type,amount";
    private final Path file;
    public CsvTransactionRepository(Path file) { this.file = file; }

    public List<Transaction> findAll() throws IOException {
        if (Files.notExists(file)) return new ArrayList<>();
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        List<Transaction> result = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).isBlank()) continue;
            try {
                List<String> f = parse(lines.get(i));
                if (f.size() != 6) throw new IllegalArgumentException("Expected six columns.");
                result.add(new Transaction(f.get(0), LocalDate.parse(f.get(1)), f.get(2), f.get(3),
                        TransactionType.valueOf(f.get(4)), new BigDecimal(f.get(5))));
            } catch (RuntimeException ex) {
                throw new IOException("Invalid transaction on CSV line " + (i + 1) + ": " + ex.getMessage(), ex);
            }
        }
        return result;
    }
    public void save(Transaction transaction) throws IOException {
        List<Transaction> all = findAll(); all.add(transaction); write(all);
    }
    public void saveAll(List<Transaction> transactions) throws IOException {
        List<Transaction> all = findAll(); all.addAll(transactions); write(all);
    }
    private void write(List<Transaction> items) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        List<String> lines = new ArrayList<>(); lines.add(HEADER);
        for (Transaction t : items) lines.add(String.join(",", csv(t.id()), csv(t.date().toString()),
                csv(t.description()), csv(t.category()), csv(t.type().name()), csv(t.amount().toPlainString())));
        Files.write(file, lines, StandardCharsets.UTF_8);
    }
    private static String csv(String s) {
        return (s.contains(",") || s.contains("\"") || s.contains("\n"))
                ? "\"" + s.replace("\"", "\"\"") + "\"" : s;
    }
    private static List<String> parse(String line) {
        List<String> fields = new ArrayList<>(); StringBuilder value = new StringBuilder(); boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') { value.append('"'); i++; }
                else quoted = !quoted;
            } else if (c == ',' && !quoted) { fields.add(value.toString()); value.setLength(0); }
            else value.append(c);
        }
        if (quoted) throw new IllegalArgumentException("Unclosed quoted CSV field.");
        fields.add(value.toString()); return fields;
    }
}
