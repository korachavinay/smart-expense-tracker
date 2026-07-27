package com.expensetracker.service;

import com.expensetracker.model.Transaction;
import com.expensetracker.util.ConsoleUI;

import java.io.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Core service layer: owns the in-memory transaction/budget state,
 * persists it to disk as CSV, and exposes all reporting operations
 * used by the UI layer.
 */
public class ExpenseManager {

    private final List<Transaction> transactions = new ArrayList<>();
    private final Map<String, Double> categoryBudgets = new LinkedHashMap<>(); // category(lower) -> monthly budget

    private static final String DATA_DIR = "data";
    private static final String DATA_FILE = DATA_DIR + File.separator + "expenses.csv";
    private static final String BUDGET_FILE = DATA_DIR + File.separator + "budgets.csv";
    private static final String REPORT_FILE = DATA_DIR + File.separator + "report.txt";

    private int sequence = 1;

    public ExpenseManager() {
        loadTransactions();
        loadBudgets();
    }

    // ---------------------------------------------------------------- Add/Remove

    public Transaction addTransaction(String description, double amount, String category, LocalDate date) {
        String id = String.format("T%04d", sequence++);
        Transaction t = new Transaction(id, description.trim(), amount, capitalize(category.trim()), date);
        transactions.add(t);
        saveTransactions();
        return t;
    }

    public boolean deleteTransaction(String id) {
        boolean removed = transactions.removeIf(t -> t.getId().equalsIgnoreCase(id));
        if (removed) saveTransactions();
        return removed;
    }

    // ---------------------------------------------------------------- Viewing

    public List<Transaction> getAllTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    public List<Transaction> getByCategory(String category) {
        return transactions.stream()
                .filter(t -> t.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    public List<Transaction> search(String keyword) {
        String k = keyword.toLowerCase();
        return transactions.stream()
                .filter(t -> t.getDescription().toLowerCase().contains(k)
                        || t.getCategory().toLowerCase().contains(k))
                .collect(Collectors.toList());
    }

    /** Returns transactions sorted by amount, highest first. */
    public List<Transaction> topExpenses(int limit) {
        return transactions.stream()
                .sorted(Comparator.comparingDouble(Transaction::getAmount).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    // ---------------------------------------------------------------- Budgeting

    public void setBudget(String category, double amount) {
        categoryBudgets.put(category.trim().toLowerCase(), amount);
        saveBudgets();
    }

    public Map<String, Double> getBudgets() {
        return Collections.unmodifiableMap(categoryBudgets);
    }

    /** category(lowercase) -> spent this month */
    public Map<String, Double> spendThisMonth() {
        YearMonth currentMonth = YearMonth.now();
        Map<String, Double> spend = new LinkedHashMap<>();
        for (Transaction t : transactions) {
            if (YearMonth.from(t.getDate()).equals(currentMonth)) {
                String cat = t.getCategory().toLowerCase();
                spend.merge(cat, t.getAmount(), Double::sum);
            }
        }
        return spend;
    }

    // ---------------------------------------------------------------- Stats

    public double getTotalSpent() {
        return transactions.stream().mapToDouble(Transaction::getAmount).sum();
    }

    public double getAverageSpent() {
        return transactions.isEmpty() ? 0 : getTotalSpent() / transactions.size();
    }

    /** category -> total spent (all time), sorted descending by amount. */
    public Map<String, Double> categoryBreakdown() {
        Map<String, Double> totals = new LinkedHashMap<>();
        for (Transaction t : transactions) {
            totals.merge(t.getCategory(), t.getAmount(), Double::sum);
        }
        return totals.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }

    public Map<YearMonth, Double> monthlyTotals() {
        Map<YearMonth, Double> totals = new TreeMap<>();
        for (Transaction t : transactions) {
            totals.merge(YearMonth.from(t.getDate()), t.getAmount(), Double::sum);
        }
        return totals;
    }

    // ---------------------------------------------------------------- Reports

    /** Writes a plain-text summary report to data/report.txt and returns the path. */
    public String exportReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("SMART EXPENSE TRACKER - SUMMARY REPORT\n");
        sb.append("Generated: ").append(LocalDate.now()).append("\n");
        sb.append(ConsoleUI.line('=').replaceAll("\u001B\\[[;\\d]*m", "")).append("\n\n");

        sb.append(String.format("Total transactions : %d%n", transactions.size()));
        sb.append(String.format("Total spent        : Rs.%.2f%n", getTotalSpent()));
        sb.append(String.format("Average per entry   : Rs.%.2f%n%n", getAverageSpent()));

        sb.append("Category breakdown:\n");
        for (Map.Entry<String, Double> e : categoryBreakdown().entrySet()) {
            sb.append(String.format("  %-15s Rs.%.2f%n", e.getKey(), e.getValue()));
        }

        sb.append("\nMonthly totals:\n");
        for (Map.Entry<YearMonth, Double> e : monthlyTotals().entrySet()) {
            sb.append(String.format("  %-10s Rs.%.2f%n", e.getKey(), e.getValue()));
        }

        try {
            File dir = new File(DATA_DIR);
            if (!dir.exists()) dir.mkdirs();
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(REPORT_FILE))) {
                writer.write(sb.toString());
            }
            return REPORT_FILE;
        } catch (IOException e) {
            return null;
        }
    }

    // ---------------------------------------------------------------- Persistence

    private void saveTransactions() {
        try {
            File dir = new File(DATA_DIR);
            if (!dir.exists()) dir.mkdirs();
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_FILE))) {
                for (Transaction t : transactions) {
                    writer.write(t.toCSV());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            ConsoleUI.error("Could not save transactions: " + e.getMessage());
        }
    }

    private void loadTransactions() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                try {
                    Transaction t = Transaction.fromCSV(line);
                    transactions.add(t);
                    int num = extractSequence(t.getId());
                    if (num >= sequence) sequence = num + 1;
                } catch (Exception ex) {
                    ConsoleUI.warn("Skipping malformed record: " + line);
                }
            }
        } catch (IOException e) {
            ConsoleUI.error("Could not load transactions: " + e.getMessage());
        }
    }

    private void saveBudgets() {
        try {
            File dir = new File(DATA_DIR);
            if (!dir.exists()) dir.mkdirs();
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(BUDGET_FILE))) {
                for (Map.Entry<String, Double> entry : categoryBudgets.entrySet()) {
                    writer.write(entry.getKey() + "," + entry.getValue());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            ConsoleUI.error("Could not save budgets: " + e.getMessage());
        }
    }

    private void loadBudgets() {
        File file = new File(BUDGET_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    categoryBudgets.put(parts[0], Double.parseDouble(parts[1]));
                }
            }
        } catch (IOException e) {
            ConsoleUI.error("Could not load budgets: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------- Helpers

    private static int extractSequence(String id) {
        try {
            return Integer.parseInt(id.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static String capitalize(String s) {
        if (s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
