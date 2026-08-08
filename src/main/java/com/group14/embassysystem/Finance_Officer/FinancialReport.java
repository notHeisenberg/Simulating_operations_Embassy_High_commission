package com.group14.embassysystem.Finance_Officer;

import java.time.LocalDate;

/**
 * Model for a generated financial report that can be reviewed and submitted.
 */
public class FinancialReport {
    private final LocalDate reportingPeriod;
    private final double totalIncome;
    private final double totalExpenditure;
    private final double approvedBudget;
    private final double budgetDifference;
    private final String notes;
    private String status;

    public FinancialReport(LocalDate reportingPeriod, double totalIncome, double totalExpenditure,
                           double approvedBudget, double budgetDifference, String notes) {
        this.reportingPeriod = reportingPeriod;
        this.totalIncome = totalIncome;
        this.totalExpenditure = totalExpenditure;
        this.approvedBudget = approvedBudget;
        this.budgetDifference = budgetDifference;
        this.notes = notes;
        this.status = "Generated";
    }

    public LocalDate getReportingPeriod() {
        return reportingPeriod;
    }

    public double getTotalIncome() {
        return totalIncome;
    }

    public double getTotalExpenditure() {
        return totalExpenditure;
    }

    public double getApprovedBudget() {
        return approvedBudget;
    }

    public double getBudgetDifference() {
        return budgetDifference;
    }

    public String getNotes() {
        return notes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
