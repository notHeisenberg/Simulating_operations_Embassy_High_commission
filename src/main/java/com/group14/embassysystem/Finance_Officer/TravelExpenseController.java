package com.group14.embassysystem.Finance_Officer;

import com.group14.embassysystem.EmbassySystemApplication;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;

/**
 * Implements Finance Officer Goal 3: calculate and verify travelling expenses.
 */
public class TravelExpenseController {
    private static final double PLANE_COST = 10000;
    private static final double SHIP_COST = 20000;
    private static final double SUPPLY_UNIT_COST = 1000;

    private final ObservableList<TravelExpense> calculatedExpenses = FXCollections.observableArrayList();

    @FXML
    private TextField approvedBudgetTextField;
    @FXML
    private ComboBox<String> vehicleComboBox;
    @FXML
    private TextField supplyCountTextField;
    @FXML
    private Label vehicleCostLabel;
    @FXML
    private Label calculationLabel;
    @FXML
    private Label approvalStatusLabel;
    @FXML
    private TableView<TravelExpense> travelExpenseTableView;
    @FXML
    private TableColumn<TravelExpense, Double> approvedBudgetColumn;
    @FXML
    private TableColumn<TravelExpense, String> vehicleColumn;
    @FXML
    private TableColumn<TravelExpense, Integer> supplyCountColumn;
    @FXML
    private TableColumn<TravelExpense, Double> travelCostColumn;
    @FXML
    private TableColumn<TravelExpense, Double> supplyCostColumn;
    @FXML
    private TableColumn<TravelExpense, Double> totalExpenseColumn;
    @FXML
    private TableColumn<TravelExpense, String> decisionColumn;

    @FXML
    public void initialize() {
        vehicleComboBox.setItems(FXCollections.observableArrayList("Plane", "Ship"));
        approvedBudgetColumn.setCellValueFactory(new PropertyValueFactory<>("approvedBudget"));
        vehicleColumn.setCellValueFactory(new PropertyValueFactory<>("vehicle"));
        supplyCountColumn.setCellValueFactory(new PropertyValueFactory<>("supplyCount"));
        travelCostColumn.setCellValueFactory(new PropertyValueFactory<>("travelCost"));
        supplyCostColumn.setCellValueFactory(new PropertyValueFactory<>("supplyCost"));
        totalExpenseColumn.setCellValueFactory(new PropertyValueFactory<>("totalExpense"));
        decisionColumn.setCellValueFactory(new PropertyValueFactory<>("approvalStatus"));
        travelExpenseTableView.setItems(calculatedExpenses);
    }

    @FXML
    private void handleVehicleSelection() {
        String vehicle = vehicleComboBox.getValue();
        if (vehicle == null) {
            vehicleCostLabel.setText("Select a vehicle to view its travel cost.");
            return;
        }

        vehicleCostLabel.setText(vehicle + " travel cost: " + formatMoney(getTravelCost(vehicle)));
    }

    @FXML
    private void handleCalculateTotalExpenses() {
        Double approvedBudget = parsePositiveAmount(approvedBudgetTextField, "Approved spending budget");
        if (approvedBudget == null) {
            return;
        }

        String vehicle = vehicleComboBox.getValue();
        if (vehicle == null) {
            showAlert(Alert.AlertType.WARNING, "Vehicle Required", "Select Plane or Ship before calculating expenses.");
            return;
        }

        Integer supplyCount = parseSupplyCount();
        if (supplyCount == null) {
            return;
        }

        double travelCost = getTravelCost(vehicle);
        double supplyCost = supplyCount * SUPPLY_UNIT_COST;
        TravelExpense travelExpense = new TravelExpense(approvedBudget, vehicle, supplyCount, travelCost, supplyCost);
        calculatedExpenses.setAll(travelExpense);

        calculationLabel.setText("Verified calculation: " + formatMoney(travelCost) + " (travel) + "
                + formatMoney(supplyCost) + " (" + supplyCount + " supplies × "
                + formatMoney(SUPPLY_UNIT_COST) + ") = " + formatMoney(travelExpense.getTotalExpense()));

        if (travelExpense.getTotalExpense() <= travelExpense.getApprovedBudget()) {
            approvalStatusLabel.setText("Traveling Approved - remaining budget: "
                    + formatMoney(travelExpense.getApprovedBudget() - travelExpense.getTotalExpense()));
            showAlert(Alert.AlertType.INFORMATION, "Traveling Approved",
                    "Total expenses are within the approved spending budget.");
        } else {
            approvalStatusLabel.setText("Traveling Not Approved - amount over budget: "
                    + formatMoney(travelExpense.getTotalExpense() - travelExpense.getApprovedBudget()));
            showAlert(Alert.AlertType.WARNING, "Traveling Not Approved",
                    "Total expenses exceed the approved spending budget. Adjust the request and calculate again.");
        }
    }

    @FXML
    private void handleClear() {
        approvedBudgetTextField.clear();
        vehicleComboBox.getSelectionModel().clearSelection();
        supplyCountTextField.clear();
        vehicleCostLabel.setText("Select a vehicle to view its travel cost.");
        calculationLabel.setText("");
        approvalStatusLabel.setText("");
        calculatedExpenses.clear();
        approvedBudgetTextField.requestFocus();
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

    private Double parsePositiveAmount(TextField field, String fieldName) {
        String input = field.getText().trim();
        if (input.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, fieldName + " Required", fieldName + " cannot be empty.");
            return null;
        }

        try {
            double amount = Double.parseDouble(input);
            if (amount <= 0) {
                showAlert(Alert.AlertType.WARNING, "Invalid " + fieldName,
                        fieldName + " must be greater than zero.");
                return null;
            }
            return amount;
        } catch (NumberFormatException exception) {
            showAlert(Alert.AlertType.WARNING, "Invalid " + fieldName,
                    fieldName + " must be a valid number.");
            return null;
        }
    }

    private Integer parseSupplyCount() {
        String input = supplyCountTextField.getText().trim();
        if (input.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Supply Count Required", "Enter the total number of supplies.");
            return null;
        }

        try {
            int supplyCount = Integer.parseInt(input);
            if (supplyCount < 0) {
                showAlert(Alert.AlertType.WARNING, "Invalid Supply Count",
                        "The number of supplies cannot be negative.");
                return null;
            }
            return supplyCount;
        } catch (NumberFormatException exception) {
            showAlert(Alert.AlertType.WARNING, "Invalid Supply Count",
                    "The number of supplies must be a whole number.");
            return null;
        }
    }

    private double getTravelCost(String vehicle) {
        return "Plane".equals(vehicle) ? PLANE_COST : SHIP_COST;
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
