package com.expensetracker;

import com.expensetracker.model.Transaction;
import com.expensetracker.service.ExpenseManager;
import com.expensetracker.util.ConsoleUI;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Command-line entry point. Responsible only for I/O and menu flow;
 * all business logic lives in {@link ExpenseManager}.
 */
public class Main {

    private static final Scanner SCANNER = new Scanner(System.in);
    private static final ExpenseManager MANAGER = new ExpenseManager();

    public static void main(String[] args) {
        ConsoleUI.banner();
        boolean running = true;

        while (running) {
            printMenu();
            String choice = prompt("Select an option");

            switch (choice) {
                case "1": addTransactionFlow(); break;
                case "2": viewAllTransactions(); break;
                case "3": viewByCategoryFlow(); break;
                case "4": searchFlow(); break;
                case "5": setBudgetFlow(); break;
                case "6": budgetStatus(); break;
                case "7": monthlySummary(); break;
                case "8": statsOverview(); break;
                case "9": deleteFlow(); break;
                case "10": exportReportFlow(); break;
                case "0":
                    running = false;
                    ConsoleUI.success("Thank you for using Smart Expense Tracker. Goodbye!");
                    break;
                default:
                    ConsoleUI.error("Invalid option. Please choose a number from the menu.");
            }
        }
        SCANNER.close();
    }

    // ---------------------------------------------------------------- Menu

    private static void printMenu() {
        System.out.println();
        System.out.println(ConsoleUI.GRAY + ConsoleUI.line('=') + ConsoleUI.RESET);
        System.out.println(ConsoleUI.BOLD + "  MAIN MENU" + ConsoleUI.RESET);
        System.out.println(ConsoleUI.GRAY + ConsoleUI.line('-') + ConsoleUI.RESET);
        System.out.println("   1. Add transaction");
        System.out.println("   2. View all transactions");
        System.out.println("   3. View transactions by category");
        System.out.println("   4. Search transactions");
        System.out.println("   5. Set monthly budget for a category");
        System.out.println("   6. Check budget status");
        System.out.println("   7. Monthly spending summary");
        System.out.println("   8. Statistics overview (top expenses, averages)");
        System.out.println("   9. Delete a transaction");
        System.out.println("  10. Export summary report to file");
        System.out.println("   0. Exit");
        System.out.println(ConsoleUI.GRAY + ConsoleUI.line('=') + ConsoleUI.RESET);
    }

    // ---------------------------------------------------------------- 1. Add

    private static void addTransactionFlow() {
        ConsoleUI.section("Add a New Transaction");

        String description = prompt("Description");
        if (description.isEmpty()) {
            ConsoleUI.error("Description cannot be empty.");
            return;
        }

        Double amount = promptAmount("Amount (Rs.)");
        if (amount == null) return;

        String category = prompt("Category (e.g., Food, Travel, Rent)");
        if (category.isEmpty()) category = "Uncategorized";

        LocalDate date = promptDate("Date (YYYY-MM-DD, blank = today)");
        if (date == null) return;

        Transaction t = MANAGER.addTransaction(description, amount, category, date);
        ConsoleUI.success("Transaction recorded: " + t);
    }

    // ---------------------------------------------------------------- 2. View all

    private static void viewAllTransactions() {
        ConsoleUI.section("All Transactions");
        printTable(MANAGER.getAllTransactions());
    }

    // ---------------------------------------------------------------- 3. By category

    private static void viewByCategoryFlow() {
        String category = prompt("Category to filter by");
        ConsoleUI.section("Transactions in \"" + category + "\"");
        printTable(MANAGER.getByCategory(category));
    }

    // ---------------------------------------------------------------- 4. Search

    private static void searchFlow() {
        String keyword = prompt("Search keyword (matches description or category)");
        ConsoleUI.section("Search results for \"" + keyword + "\"");
        printTable(MANAGER.search(keyword));
    }

    // ---------------------------------------------------------------- 5. Set budget

    private static void setBudgetFlow() {
        ConsoleUI.section("Set Monthly Budget");
        String category = prompt("Category");
        if (category.isEmpty()) {
            ConsoleUI.error("Category cannot be empty.");
            return;
        }
        Double amount = promptAmount("Monthly budget (Rs.)");
        if (amount == null) return;

        MANAGER.setBudget(category, amount);
        ConsoleUI.success(String.format("Budget for '%s' set to Rs.%.2f", category, amount));
    }

    // ---------------------------------------------------------------- 6. Budget status

    private static void budgetStatus() {
        ConsoleUI.section("Budget Status - " + YearMonth.now());
        Map<String, Double> budgets = MANAGER.getBudgets();
        if (budgets.isEmpty()) {
            ConsoleUI.info("No budgets have been set yet. Use option 5 to create one.");
            return;
        }

        Map<String, Double> spend = MANAGER.spendThisMonth();
        for (Map.Entry<String, Double> entry : budgets.entrySet()) {
            String category = entry.getKey();
            double budget = entry.getValue();
            double spent = spend.getOrDefault(category, 0.0);
            double fraction = budget == 0 ? 0 : spent / budget;

            System.out.printf("  %-14s Rs.%-10.2f spent of Rs.%-10.2f  %s%n",
                    capitalize(category), spent, budget, ConsoleUI.bar(fraction, 20));

            if (spent > budget) {
                ConsoleUI.warn(String.format("Over budget by Rs.%.2f", spent - budget));
            }
        }
    }

    // ---------------------------------------------------------------- 7. Monthly summary

    private static void monthlySummary() {
        ConsoleUI.section("Monthly Spending Summary");
        Map<YearMonth, Double> totals = MANAGER.monthlyTotals();
        if (totals.isEmpty()) {
            ConsoleUI.info("No data available yet.");
            return;
        }
        double max = totals.values().stream().mapToDouble(Double::doubleValue).max().orElse(1);
        for (Map.Entry<YearMonth, Double> entry : totals.entrySet()) {
            double fraction = max == 0 ? 0 : entry.getValue() / max;
            System.out.printf("  %-10s Rs.%-10.2f %s%n",
                    entry.getKey(), entry.getValue(), ConsoleUI.bar(fraction, 24));
        }
    }

    // ---------------------------------------------------------------- 8. Stats

    private static void statsOverview() {
        ConsoleUI.section("Statistics Overview");
        System.out.printf("  Total transactions : %d%n", MANAGER.getAllTransactions().size());
        System.out.printf("  Total spent         : Rs.%.2f%n", MANAGER.getTotalSpent());
        System.out.printf("  Average per entry    : Rs.%.2f%n", MANAGER.getAverageSpent());

        System.out.println();
        System.out.println(ConsoleUI.BOLD + "  Top 5 expenses:" + ConsoleUI.RESET);
        List<Transaction> top = MANAGER.topExpenses(5);
        if (top.isEmpty()) {
            ConsoleUI.info("No transactions recorded yet.");
        } else {
            printTable(top);
        }

        System.out.println();
        System.out.println(ConsoleUI.BOLD + "  Spending by category:" + ConsoleUI.RESET);
        Map<String, Double> breakdown = MANAGER.categoryBreakdown();
        double max = breakdown.values().stream().mapToDouble(Double::doubleValue).max().orElse(1);
        for (Map.Entry<String, Double> entry : breakdown.entrySet()) {
            double fraction = max == 0 ? 0 : entry.getValue() / max;
            System.out.printf("  %-14s Rs.%-10.2f %s%n", entry.getKey(), entry.getValue(), ConsoleUI.bar(fraction, 24));
        }
    }

    // ---------------------------------------------------------------- 9. Delete

    private static void deleteFlow() {
        String id = prompt("Transaction ID to delete (e.g., T0001)");
        boolean deleted = MANAGER.deleteTransaction(id);
        if (deleted) {
            ConsoleUI.success("Transaction " + id + " deleted.");
        } else {
            ConsoleUI.error("No transaction found with ID: " + id);
        }
    }

    // ---------------------------------------------------------------- 10. Export

    private static void exportReportFlow() {
        String path = MANAGER.exportReport();
        if (path != null) {
            ConsoleUI.success("Report exported to: " + path);
        } else {
            ConsoleUI.error("Failed to export report.");
        }
    }

    // ---------------------------------------------------------------- Table rendering

    private static void printTable(List<Transaction> list) {
        if (list.isEmpty()) {
            ConsoleUI.info("No transactions to display.");
            return;
        }
        System.out.printf("  %-6s %-22s %-12s %-14s %s%n", "ID", "Description", "Amount", "Category", "Date");
        System.out.println("  " + ConsoleUI.GRAY + "-".repeat(62) + ConsoleUI.RESET);
        for (Transaction t : list) {
            System.out.printf("  %-6s %-22s Rs.%-9.2f %-14s %s%n",
                    t.getId(), truncate(t.getDescription(), 22), t.getAmount(), t.getCategory(), t.getDate());
        }
    }

    private static String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    // ---------------------------------------------------------------- Input helpers

    private static String prompt(String label) {
        System.out.print("  " + label + ": ");
        return SCANNER.nextLine().trim();
    }

    private static Double promptAmount(String label) {
        String raw = prompt(label);
        try {
            double value = Double.parseDouble(raw);
            if (value <= 0) {
                ConsoleUI.error("Amount must be greater than zero.");
                return null;
            }
            return value;
        } catch (NumberFormatException e) {
            ConsoleUI.error("Invalid amount. Please enter a numeric value (e.g., 250.50).");
            return null;
        }
    }

    private static LocalDate promptDate(String label) {
        String raw = prompt(label);
        if (raw.isEmpty()) return LocalDate.now();
        try {
            return LocalDate.parse(raw);
        } catch (DateTimeParseException e) {
            ConsoleUI.error("Invalid date format. Use YYYY-MM-DD.");
            return null;
        }
    }
}
