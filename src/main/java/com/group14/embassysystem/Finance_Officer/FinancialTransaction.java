package com.group14.embassysystem.Finance_Officer;

import java.time.LocalDate;

/**
 * Represents one income or expense record used in financial reporting.
 */
public class FinancialTransaction {
    private final LocalDate transactionDate;
    private final String transactionType;
    private final String description;
    private final double amount;

    public FinancialTransaction(LocalDate transactionDate, String transactionType, String description, double amount) {
        this.transactionDate = transactionDate;
        this.transactionType = transactionType;
        this.description = description;
        this.amount = amount;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public String getDescription() {
        return description;
    }

    public double getAmount() {
        return amount;
    }
}
