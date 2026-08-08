package com.group14.embassysystem.Finance_Officer;

import com.group14.embassysystem.EmbassySystemApplication;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;

import java.io.IOException;

/**
 * Entry dashboard for Finance Officer goals.
 */
public class FinanceOfficerDashboardController {
    @FXML
    private void handleBudgetManagement() {
        try {
            EmbassySystemApplication.changeScene(
                    "/com/group14/embassysystem/Finance_Officer/BudgetManagement.fxml",
                    "Embassy System - Budget Management");
        } catch (IOException exception) {
            showNavigationError();
        }
    }

    @FXML
    private void handleFinancialReporting() {
        try {
            EmbassySystemApplication.changeScene(
                    "/com/group14/embassysystem/Finance_Officer/FinancialReporting.fxml",
                    "Embassy System - Financial Reporting");
        } catch (IOException exception) {
            showNavigationError();
        }
    }

    @FXML
    private void handleTravelExpenses() {
        try {
            EmbassySystemApplication.changeScene(
                    "/com/group14/embassysystem/Finance_Officer/TravelExpense.fxml",
                    "Embassy System - Travelling Expenses");
        } catch (IOException exception) {
            showNavigationError();
        }
    }

    @FXML
    private void handleLogout() {
        try {
            EmbassySystemApplication.changeScene("/com/group14/embassysystem/LoginDashboard.fxml", "Embassy System - Login");
        } catch (IOException exception) {
            showNavigationError();
        }
    }

    private void showNavigationError() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Navigation Error");
        alert.setHeaderText(null);
        alert.setContentText("The login screen could not be opened.");
        alert.showAndWait();
    }
}
