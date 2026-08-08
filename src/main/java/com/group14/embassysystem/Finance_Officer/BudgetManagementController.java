package com.group14.embassysystem.Finance_Officer;

import com.group14.embassysystem.EmbassySystemApplication;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.time.LocalDate;

/**
 * Implements Finance Officer Goal 1: create, validate, save and report budgets.
 */
public class BudgetManagementController {
    private final ObservableList<Budget> budgets = FinanceDataStore.getBudgets();

    @FXML
    private DatePicker budgetPeriodDatePicker;
    @FXML
    private TextField availableFundsTextField;
    @FXML
    private TextField expectedIncomeTextField;
    @FXML
    private TextField salaryExpenseTextField;
    @FXML
    private TextField suppliesExpenseTextField;
    @FXML
    private TextField securityExpenseTextField;
    @FXML
    private TextField actualSpendingTextField;
    @FXML
    private Label calculationSummaryLabel;
    @FXML
    private Label reportSummaryLabel;
    @FXML
    private TableView<Budget> budgetTableView;
    @FXML
    private TableColumn<Budget, LocalDate> periodColumn;
    @FXML
    private TableColumn<Budget, Double> incomeColumn;
    @FXML
    private TableColumn<Budget, Double> availableFundsColumn;
    @FXML
    private TableColumn<Budget, Double> projectedExpenseColumn;
    @FXML
    private TableColumn<Budget, Double> remainingFundsColumn;
    @FXML
    private TableColumn<Budget, Double> actualSpendingColumn;
    @FXML
    private TableColumn<Budget, String> statusColumn;

    @FXML
    public void initialize() {
        periodColumn.setCellValueFactory(new PropertyValueFactory<>("budgetPeriod"));
        incomeColumn.setCellValueFactory(new PropertyValueFactory<>("expectedIncome"));
        availableFundsColumn.setCellValueFactory(new PropertyValueFactory<>("availableFunds"));
        projectedExpenseColumn.setCellValueFactory(new PropertyValueFactory<>("projectedExpenditure"));
        remainingFundsColumn.setCellValueFactory(new PropertyValueFactory<>("remainingFunds"));
        actualSpendingColumn.setCellValueFactory(new PropertyValueFactory<>("actualSpending"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        budgetTableView.setItems(budgets);
    }

    @FXML
    private void handleCalculate() {
        Budget budget = buildBudgetFromForm();
        if (budget == null) {
            return;
        }

        calculationSummaryLabel.setText("Projected expenditure: " + formatMoney(budget.getProjectedExpenditure())
                + " | Remaining funds: " + formatMoney(budget.getRemainingFunds()));

        if (budget.getProjectedExpenditure() > budget.getAvailableFunds()) {
            showAlert(Alert.AlertType.WARNING, "Budget Limit Exceeded",
                    "Projected expenses exceed available funds by "
                            + formatMoney(budget.getProjectedExpenditure() - budget.getAvailableFunds())
                            + ". Please adjust the planned expenses before approval.");
        } else {
            showAlert(Alert.AlertType.INFORMATION, "Budget Calculation Complete",
                    "The projected expenses are within the available funds.");
        }
    }

    @FXML
    private void handleApproveAndSave() {
        Budget budget = buildBudgetFromForm();
        if (budget == null) {
            return;
        }
        if (budget.getProjectedExpenditure() > budget.getAvailableFunds()) {
            showAlert(Alert.AlertType.ERROR, "Budget Cannot Be Approved",
                    "Projected expenses must not exceed available funds. Adjust the budget and calculate again.");
            return;
        }
        if (budgets.stream().anyMatch(existing -> existing.getBudgetPeriod().equals(budget.getBudgetPeriod()))) {
            showAlert(Alert.AlertType.WARNING, "Duplicate Budget Period",
                    "A budget already exists for the selected period. Select a different period.");
            return;
        }

        budgets.add(budget);
        FinanceDataStore.addApprovedBudgetTransactions(budget);
        budgetTableView.getSelectionModel().select(budget);
        calculationSummaryLabel.setText("Approved budget saved. Remaining funds: "
                + formatMoney(budget.getRemainingFunds()));
        showAlert(Alert.AlertType.INFORMATION, "Budget Approved and Saved",
                "The finalized budget has been saved successfully.");
    }

    @FXML
    private void handleUpdateActualSpending() {
        Budget selectedBudget = budgetTableView.getSelectionModel().getSelectedItem();
        if (selectedBudget == null) {
            showAlert(Alert.AlertType.WARNING, "Budget Selection Required",
                    "Select an approved budget from the table before updating actual spending.");
            return;
        }

        Double actualSpending = parseNonNegativeAmount(actualSpendingTextField, "Actual spending", false);
        if (actualSpending == null) {
            return;
        }

        selectedBudget.setActualSpending(actualSpending);
        budgetTableView.refresh();
        String balance = formatMoney(selectedBudget.getSpendingBalance());
        if (selectedBudget.getActualSpending() > selectedBudget.getAvailableFunds()) {
            showAlert(Alert.AlertType.WARNING, "Actual Spending Exceeds Budget",
                    "Actual spending is over the approved budget. Current balance: " + balance);
        } else {
            showAlert(Alert.AlertType.INFORMATION, "Actual Spending Updated",
                    "Actual spending is being monitored. Current balance: " + balance);
        }
    }

    @FXML
    private void handleGenerateBudgetReport() {
        if (budgets.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "No Approved Budget",
                    "Approve and save at least one budget before generating a report.");
            return;
        }

        double totalIncome = budgets.stream().mapToDouble(Budget::getExpectedIncome).sum();
        double totalProjectedExpense = budgets.stream().mapToDouble(Budget::getProjectedExpenditure).sum();
        double totalRemainingFunds = budgets.stream().mapToDouble(Budget::getRemainingFunds).sum();
        reportSummaryLabel.setText("Budget report: Income " + formatMoney(totalIncome)
                + " | Expenses " + formatMoney(totalProjectedExpense)
                + " | Remaining funds " + formatMoney(totalRemainingFunds));
        showAlert(Alert.AlertType.INFORMATION, "Budget Report Generated",
                "The report is displayed below and includes income, projected expenses, and remaining funds.");
    }

    @FXML
    private void handleClearForm() {
        budgetPeriodDatePicker.setValue(null);
        availableFundsTextField.clear();
        expectedIncomeTextField.clear();
        salaryExpenseTextField.clear();
        suppliesExpenseTextField.clear();
        securityExpenseTextField.clear();
        actualSpendingTextField.clear();
        calculationSummaryLabel.setText("Enter budget information and select Calculate Projected Expenses.");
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

    private Budget buildBudgetFromForm() {
        LocalDate period = budgetPeriodDatePicker.getValue();
        if (period == null) {
            showAlert(Alert.AlertType.WARNING, "Budget Period Required", "Select a budget period.");
            return null;
        }

        Double availableFunds = parseNonNegativeAmount(availableFundsTextField, "Available funds", true);
        Double expectedIncome = parseNonNegativeAmount(expectedIncomeTextField, "Expected income", false);
        Double salaryExpense = parseNonNegativeAmount(salaryExpenseTextField, "Salary expense", false);
        Double suppliesExpense = parseNonNegativeAmount(suppliesExpenseTextField, "Supplies expense", false);
        Double securityExpense = parseNonNegativeAmount(securityExpenseTextField, "Security expense", false);
        if (availableFunds == null || expectedIncome == null || salaryExpense == null
                || suppliesExpense == null || securityExpense == null) {
            return null;
        }

        return new Budget(period, availableFunds, expectedIncome, salaryExpense,
                suppliesExpense, securityExpense, 0.0);
    }

    private Double parseNonNegativeAmount(TextField field, String fieldName, boolean mustBePositive) {
        String input = field.getText().trim();
        if (input.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, fieldName + " Required", fieldName + " cannot be empty.");
            return null;
        }

        try {
            double value = Double.parseDouble(input);
            if (value < 0 || (mustBePositive && value == 0)) {
                String requirement = mustBePositive ? "greater than zero" : "zero or greater";
                showAlert(Alert.AlertType.WARNING, "Invalid " + fieldName,
                        fieldName + " must be " + requirement + ".");
                return null;
            }
            return value;
        } catch (NumberFormatException exception) {
            showAlert(Alert.AlertType.WARNING, "Invalid " + fieldName,
                    fieldName + " must be a valid number.");
            return null;
        }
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
