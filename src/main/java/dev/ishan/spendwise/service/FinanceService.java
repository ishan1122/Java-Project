package dev.ishan.spendwise.service;

import dev.ishan.spendwise.model.*;
import dev.ishan.spendwise.repository.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

public class FinanceService {
    private final TransactionRepository transactions;
    private final BudgetRepository budgets;
    public FinanceService(TransactionRepository transactions, BudgetRepository budgets) {
        this.transactions = transactions; this.budgets = budgets;
    }
    public void add(Transaction transaction) throws IOException { transactions.save(transaction); }
    public List<Transaction> allTransactions() throws IOException {
        return transactions.findAll().stream().sorted(Comparator.comparing(Transaction::date).reversed()).toList();
    }
    public List<Transaction> transactionsFor(YearMonth month) throws IOException {
        return transactions.findAll().stream().filter(t -> YearMonth.from(t.date()).equals(month))
                .sorted(Comparator.comparing(Transaction::date).reversed()).toList();
    }
    public MonthlySummary monthlySummary(YearMonth month) throws IOException {
        List<Transaction> items = transactionsFor(month);
        BigDecimal income = total(items, TransactionType.INCOME);
        BigDecimal expenses = total(items, TransactionType.EXPENSE);
        return new MonthlySummary(month, income, expenses, income.subtract(expenses));
    }
    public Map<String, BigDecimal> spendingByCategory(YearMonth month) throws IOException {
        return transactionsFor(month).stream().filter(t -> t.type() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(t -> t.category().toLowerCase(Locale.ROOT),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::amount, BigDecimal::add)));
    }
    public List<BudgetStatus> budgetStatus(YearMonth month) throws IOException {
        Map<String, BigDecimal> spent = spendingByCategory(month);
        return budgets.findAll().stream().map(b -> {
            BigDecimal amount = spent.getOrDefault(b.category().toLowerCase(Locale.ROOT), BigDecimal.ZERO);
            BigDecimal remaining = b.monthlyLimit().subtract(amount);
            return new BudgetStatus(b.category(), b.monthlyLimit(), amount, remaining, remaining.signum() < 0);
        }).sorted(Comparator.comparing(BudgetStatus::category)).toList();
    }
    public void setBudget(Budget budget) throws IOException { budgets.save(budget); }
    public void importTransactions(List<Transaction> imported) throws IOException { transactions.saveAll(imported); }
    private static BigDecimal total(List<Transaction> items, TransactionType type) {
        return items.stream().filter(t -> t.type() == type).map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public record MonthlySummary(YearMonth month, BigDecimal income, BigDecimal expenses, BigDecimal balance) {}
}
