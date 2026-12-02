# SpendWise

A terminal-based personal finance tracker built with Java 17. It stores transactions locally in CSV files and provides monthly summaries, category spending and budget checks.

I built this project to practise keeping the command-line interface, business rules and file storage separate instead of putting the whole application in one `main` method.

## Features
- Record income and expenses.
- Browse transactions, newest first.
- View monthly income, expenses, balance and category totals.
- Set monthly budgets by category and check usage.
- Import and export transaction CSV files.
- Local-first storage; no account or remote service.

## Stack
Java 17 · Maven · JUnit 5 · `java.time` · Streams · Records · CSV persistence

## Run
Requirements: JDK 17+ and Maven.

```bash
git clone https://github.com/ishan1122/spendwise.git
cd spendwise
mvn test
mvn exec:java
```

Change the clone URL if your GitHub username or repository name differs.

## Menu
```text
1. Add transaction
2. List transactions
3. Monthly summary
4. Set category budget
5. View budget status
6. Import transactions from CSV
7. Export transactions to CSV
0. Exit
```

Dates use `YYYY-MM-DD`; reporting periods use `YYYY-MM`. Enter amounts as positive numbers and select `INCOME` or `EXPENSE`.

## Import format
```csv
date,description,category,type,amount
2026-01-05,Salary,Income,INCOME,45000.00
2026-01-06,Groceries,Food,EXPENSE,1250.50
```

## Structure
```text
src/main/java/dev/ishan/spendwise/
  SpendWiseApp.java
  model/                 # validated domain records
  repository/            # CSV persistence
  service/               # finance and budget rules
src/test/java/           # service tests
data/                    # created locally at runtime
```

The project deliberately avoids a database and framework so the core Java logic stays easy to inspect. Possible next steps: SQLite storage, editing/deleting transactions, multi-currency support and a REST API.

This is an educational tracker, not accounting, tax or investment software. Back up your local `data` folder if you need to keep its records.
