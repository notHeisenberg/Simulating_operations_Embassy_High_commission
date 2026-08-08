package com.group14.embassysystem.Finance_Officer;

import com.group14.embassysystem.EmbassySystemApplication;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implements Finance Officer Goal 2: verify, generate and submit financial reports.
 */
public class FinancialReportingController {
    private final ObservableList<FinancialTransaction> displayedTransactions = FXCollections.observableArrayList();

    private Budget approvedBudget;
    private FinancialReport generatedReport;
    private boolean recordsLoaded;
    private double totalIncome;
    private double totalExpenditure;
    private boolean hasUnusualExpenses;

    @FXML
    private DatePicker reportingPeriodDatePicker;
    @FXML
    private TableView<FinancialTransaction> transactionTableView;
    @FXML
    private TableColumn<FinancialTransaction, LocalDate> transactionDateColumn;
    @FXML
    private TableColumn<FinancialTransaction, String> transactionTypeColumn;
    @FXML
    private TableColumn<FinancialTransaction, String> descriptionColumn;
    @FXML
    private TableColumn<FinancialTransaction, Double> amountColumn;
    @FXML
    private CheckBox verifiedRecordsCheckBox;
    @FXML
    private CheckBox reviewedReportCheckBox;
    @FXML
    private TextArea notesTextArea;
    @FXML
    private Label totalsLabel;
    @FXML
    private Label budgetComparisonLabel;
    @FXML
    private Label unusualExpenseLabel;
    @FXML
    private Label reportStatusLabel;

    @FXML
    public void initialize() {
        transactionDateColumn.setCellValueFactory(new PropertyValueFactory<>("transactionDate"));
        transactionTypeColumn.setCellValueFactory(new PropertyValueFactory<>("transactionType"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        transactionTableView.setItems(displayedTransactions);
        reportingPeriodDatePicker.setValue(LocalDate.now());
    }

    @FXML
    private void handleLoadTransactions() {
        LocalDate reportingPeriod = reportingPeriodDatePicker.getValue();
        if (reportingPeriod == null) {
            showAlert(Alert.AlertType.WARNING, "Reporting Period Required",
                    "Select a reporting period before loading financial transactions.");
            return;
        }

        displayedTransactions.setAll(FinanceDataStore.getTransactionsForPeriod(reportingPeriod));
        recordsLoaded = !displayedTransactions.isEmpty();
        generatedReport = null;
        verifiedRecordsCheckBox.setSelected(false);
        reviewedReportCheckBox.setSelected(false);
        reportStatusLabel.setText("");

        if (!recordsLoaded) {
            clearCalculationLabels();
            showAlert(Alert.AlertType.WARNING, "No Transactions Found",
                    "No financial transactions are available for the selected reporting month.");
            return;
        }

        totalIncome = displayedTransactions.stream()
                .filter(transaction -> transaction.getTransactionType().equals("Income"))
                .mapToDouble(FinancialTransaction::getAmount)
                .sum();
        totalExpenditure = displayedTransactions.stream()
                .filter(transaction -> transaction.getTransactionType().equals("Expense"))
                .mapToDouble(FinancialTransaction::getAmount)
                .sum();
        totalsLabel.setText("Total income: " + formatMoney(totalIncome)
                + " | Total expenditure: " + formatMoney(totalExpenditure));

        approvedBudget = FinanceDataStore.findApprovedBudgetForPeriod(reportingPeriod);
        if (approvedBudget == null) {
            budgetComparisonLabel.setText("No approved budget was found for this period. Create one in Budget Management first.");
            unusualExpenseLabel.setText("");
            hasUnusualExpenses = false;
        } else {
            double budgetDifference = approvedBudget.getProjectedExpenditure() - totalExpenditure;
            budgetComparisonLabel.setText("Approved expense budget: "
                    + formatMoney(approvedBudget.getProjectedExpenditure())
                    + " | Difference: " + formatMoney(budgetDifference));
            updateUnusualExpenseNotice();
        }

        showAlert(Alert.AlertType.INFORMATION, "Transactions Loaded",
                "Income and expense records for the selected period are displayed in the table.");
    }

    @FXML
    private void handleVerifyRecords() {
        if (!recordsLoaded) {
            showAlert(Alert.AlertType.WARNING, "Load Records First",
                    "Load the financial transactions before verifying them.");
            return;
        }
        if (!verifiedRecordsCheckBox.isSelected()) {
            showAlert(Alert.AlertType.WARNING, "Verification Required",
                    "Select the confirmation checkbox after checking the income and expense records.");
            return;
        }

        showAlert(Alert.AlertType.INFORMATION, "Records Verified",
                "The income and expense records have been marked as verified.");
    }

    @FXML
    private void handleGenerateReport() {
        if (!recordsLoaded) {
            showAlert(Alert.AlertType.WARNING, "Load Records First",
                    "Load financial transactions before generating a report.");
            return;
        }
        if (!verifiedRecordsCheckBox.isSelected()) {
            showAlert(Alert.AlertType.WARNING, "Verification Required",
                    "Verify the income and expense records before generating the report.");
            return;
        }
        if (approvedBudget == null) {
            showAlert(Alert.AlertType.WARNING, "Approved Budget Required",
                    "Create an approved budget for this reporting period before generating the report.");
            return;
        }
        if ((hasUnusualExpenses || totalExpenditure > approvedBudget.getProjectedExpenditure())
                && notesTextArea.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Explanation Required",
                    "Enter an explanation because the report has an unusual expense or a budget difference.");
            return;
        }

        double budgetDifference = approvedBudget.getProjectedExpenditure() - totalExpenditure;
        generatedReport = new FinancialReport(reportingPeriodDatePicker.getValue(), totalIncome,
                totalExpenditure, approvedBudget.getProjectedExpenditure(), budgetDifference,
                notesTextArea.getText().trim());
        reportStatusLabel.setText("Generated report - Income: " + formatMoney(totalIncome)
                + " | Expenditure: " + formatMoney(totalExpenditure)
                + " | Budget difference: " + formatMoney(budgetDifference));
        showAlert(Alert.AlertType.INFORMATION, "Financial Report Generated",
                "The completed financial report is displayed. Review it for accuracy before submitting.");
    }

    @FXML
    private void handleSubmitReport() {
        if (generatedReport == null) {
            showAlert(Alert.AlertType.WARNING, "Generate Report First",
                    "Generate a financial report before submitting it.");
            return;
        }
        if (!reviewedReportCheckBox.isSelected()) {
            showAlert(Alert.AlertType.WARNING, "Review Confirmation Required",
                    "Review the report and select the accuracy confirmation before submitting.");
            return;
        }

        generatedReport.setStatus("Submitted");
        if (!FinanceDataStore.getReports().contains(generatedReport)) {
            FinanceDataStore.getReports().add(generatedReport);
        }
        reportStatusLabel.setText("Financial report submitted successfully. Status: " + generatedReport.getStatus());
        showAlert(Alert.AlertType.INFORMATION, "Report Submitted",
                "The financial report has been saved and submitted successfully.");
    }

    @FXML
    private void handleBackToDashboard() {
        try {
            EmbassySystemApplication.changeScene(
                    "/com/group14/embassysystem/Finance_Officer/FinanceOfficerDashboard.fxml",
                    "Embassy System - Finance Officer");
        } catch (IOException exception) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "The Finance Officer dashboard could not be opened.");
        }
    }

    private void updateUnusualExpenseNotice() {
        double unusualExpenseThreshold = approvedBudget.getProjectedExpenditure() * 0.25;
        List<String> unusualDescriptions = displayedTransactions.stream()
                .filter(transaction -> transaction.getTransactionType().equals("Expense"))
                .filter(transaction -> transaction.getAmount() > unusualExpenseThreshold)
                .map(FinancialTransaction::getDescription)
                .collect(Collectors.toList());
        hasUnusualExpenses = !unusualDescriptions.isEmpty();

        if (hasUnusualExpenses) {
            unusualExpenseLabel.setText("Unusual expense(s) above 25% of the approved expense budget: "
                    + String.join(", ", unusualDescriptions));
        } else {
            unusualExpenseLabel.setText("No unusual expenses were detected for the selected period.");
        }
    }

    private void clearCalculationLabels() {
        totalsLabel.setText("");
        budgetComparisonLabel.setText("");
        unusualExpenseLabel.setText("");
        approvedBudget = null;
        hasUnusualExpenses = false;
    }

    private String formatMoney(double value) {
        return String.format("$%,.2f", value);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
