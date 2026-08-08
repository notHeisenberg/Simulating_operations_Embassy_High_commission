package com.group14.embassysystem.Security_supervisor;

import com.group14.embassysystem.EmbassySystemApplication;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;

import java.io.IOException;

/**
 * Entry dashboard for Security Supervisor goals.
 */
public class SecuritySupervisorDashboardController {
    @FXML
    private void handleGuardPostAssignment() {
        try {
            EmbassySystemApplication.changeScene(
                    "/com/group14/embassysystem/Security_supervisor/GuardPostAssignment.fxml",
                    "Embassy System - Assign Guard Posts");
        } catch (IOException exception) {
            showNavigationError();
        }
    }

    @FXML
    private void handleVehicleSecurity() {
        try {
            EmbassySystemApplication.changeScene(
                    "/com/group14/embassysystem/Security_supervisor/VehicleSecurity.fxml",
                    "Embassy System - Vehicle Security");
        } catch (IOException exception) {
            showNavigationError();
        }
    }

    @FXML
    private void handleMessages() {
        try {
            EmbassySystemApplication.changeScene(
                    "/com/group14/embassysystem/Security_supervisor/SecurityMessages.fxml",
                    "Embassy System - Security Messages");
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
