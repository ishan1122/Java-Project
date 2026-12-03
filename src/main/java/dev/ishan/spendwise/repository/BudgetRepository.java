package dev.ishan.spendwise.repository;
import dev.ishan.spendwise.model.Budget;
import java.io.IOException;
import java.util.List;
public interface BudgetRepository {
    List<Budget> findAll() throws IOException;
    void save(Budget budget) throws IOException;
}
