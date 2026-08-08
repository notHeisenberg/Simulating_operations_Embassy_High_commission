package com.group14.embassysystem.Finance_Officer;

import java.time.LocalDate;

/**
 * In-memory model for one approved embassy budget period.
 */
public class Budget {
    private final LocalDate budgetPeriod;
    private final double availableFunds;
    private final double expectedIncome;
    private final double salaryExpense;
    private final double suppliesExpense;
    private final double securityExpense;
    private double actualSpending;

    public Budget(LocalDate budgetPeriod, double availableFunds, double expectedIncome,
                  double salaryExpense, double suppliesExpense, double securityExpense,
                  double actualSpending) {
        this.budgetPeriod = budgetPeriod;
        this.availableFunds = availableFunds;
        this.expectedIncome = expectedIncome;
        this.salaryExpense = salaryExpense;
        this.suppliesExpense = suppliesExpense;
        this.securityExpense = securityExpense;
        this.actualSpending = actualSpending;
    }

    public LocalDate getBudgetPeriod() {
        return budgetPeriod;
    }

    public double getAvailableFunds() {
        return availableFunds;
    }

    public double getExpectedIncome() {
        return expectedIncome;
    }

    public double getSalaryExpense() {
        return salaryExpense;
    }

    public double getSuppliesExpense() {
        return suppliesExpense;
    }

    public double getSecurityExpense() {
        return securityExpense;
    }

    public double getProjectedExpenditure() {
        return salaryExpense + suppliesExpense + securityExpense;
    }

    public double getRemainingFunds() {
        return availableFunds - getProjectedExpenditure();
    }

    public double getActualSpending() {
        return actualSpending;
    }

    public void setActualSpending(double actualSpending) {
        this.actualSpending = actualSpending;
    }

    public double getSpendingBalance() {
        return availableFunds - actualSpending;
    }

    public String getStatus() {
        return getProjectedExpenditure() <= availableFunds ? "Approved" : "Over Budget";
    }
}
