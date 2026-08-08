package com.group14.embassysystem.Finance_Officer;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Temporary in-memory data shared by the Finance Officer screens.
 */
public final class FinanceDataStore {
    private static final ObservableList<Budget> budgets = FXCollections.observableArrayList();
    private static final ObservableList<FinancialReport> reports = FXCollections.observableArrayList();
    private static final ObservableList<FinancialTransaction> transactions = FXCollections.observableArrayList();

    static {
        LocalDate currentMonth = LocalDate.now().withDayOfMonth(1);
        transactions.addAll(
                new FinancialTransaction(currentMonth.plusDays(2), "Income", "Visa application fees", 125000),
                new FinancialTransaction(currentMonth.plusDays(5), "Income", "Consular service fees", 80000),
                new FinancialTransaction(currentMonth.plusDays(7), "Expense", "Staff salaries", 115000),
                new FinancialTransaction(currentMonth.plusDays(11), "Expense", "Office supplies", 28000),
                new FinancialTransaction(currentMonth.plusDays(16), "Expense", "Security services", 55000),
                new FinancialTransaction(currentMonth.plusDays(20), "Expense", "Emergency equipment repair", 65000)
        );
    }

    private FinanceDataStore() {
    }

    public static ObservableList<Budget> getBudgets() {
        return budgets;
    }

    public static ObservableList<FinancialReport> getReports() {
        return reports;
    }

    /**
     * Makes an approved Goal 1 budget available to the Goal 2 financial report
     * as expected income and planned expense records for the same period.
     */
    public static void addApprovedBudgetTransactions(Budget budget) {
        LocalDate period = budget.getBudgetPeriod();
        if (budget.getExpectedIncome() > 0) {
            transactions.add(new FinancialTransaction(period, "Income",
                    "Expected income/funding from approved budget", budget.getExpectedIncome()));
        }
        if (budget.getSalaryExpense() > 0) {
            transactions.add(new FinancialTransaction(period, "Expense",
                    "Planned salary expense from approved budget", budget.getSalaryExpense()));
        }
        if (budget.getSuppliesExpense() > 0) {
            transactions.add(new FinancialTransaction(period, "Expense",
                    "Planned supplies expense from approved budget", budget.getSuppliesExpense()));
        }
        if (budget.getSecurityExpense() > 0) {
            transactions.add(new FinancialTransaction(period, "Expense",
                    "Planned security expense from approved budget", budget.getSecurityExpense()));
        }
    }

    public static ObservableList<FinancialTransaction> getTransactionsForPeriod(LocalDate period) {
        YearMonth selectedMonth = YearMonth.from(period);
        return transactions.filtered(transaction -> YearMonth.from(transaction.getTransactionDate()).equals(selectedMonth));
    }

    public static Budget findApprovedBudgetForPeriod(LocalDate period) {
        YearMonth selectedMonth = YearMonth.from(period);
        return budgets.stream()
                .filter(budget -> YearMonth.from(budget.getBudgetPeriod()).equals(selectedMonth))
                .findFirst()
                .orElse(null);
    }
}
