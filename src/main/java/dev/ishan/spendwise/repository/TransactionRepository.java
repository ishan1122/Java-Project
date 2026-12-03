package dev.ishan.spendwise.repository;
import dev.ishan.spendwise.model.Transaction;
import java.io.IOException;
import java.util.List;
public interface TransactionRepository {
    List<Transaction> findAll() throws IOException;
    void save(Transaction transaction) throws IOException;
    void saveAll(List<Transaction> transactions) throws IOException;
}
