package com.group14.embassysystem;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.Map;

/**
 * Validates the selected role and the temporary hardcoded credentials.
 */
public class LoginDashboardController {
    private static final String FINANCE_OFFICER = "Finance Officer";
    private static final String SECURITY_SUPERVISOR = "Security Supervisor";

    private final Map<String, UserAccount> accounts = Map.of(
            FINANCE_OFFICER, new UserAccount(
                    FINANCE_OFFICER,
                    "finance.officer",
                    "finance123",
                    "/com/group14/embassysystem/Finance_Officer/FinanceOfficerDashboard.fxml",
                    "Embassy System - Finance Officer"
            ),
            SECURITY_SUPERVISOR, new UserAccount(
                    SECURITY_SUPERVISOR,
                    "security.supervisor",
                    "security123",
                    "/com/group14/embassysystem/Security_supervisor/SecuritySupervisorDashboard.fxml",
                    "Embassy System - Security Supervisor"
            )
    );

    @FXML
    private ComboBox<String> roleComboBox;
    @FXML
    private TextField usernameTextField;
    @FXML
    private PasswordField passwordField;

    @FXML
    public void initialize() {
        roleComboBox.setItems(FXCollections.observableArrayList(FINANCE_OFFICER, SECURITY_SUPERVISOR));
    }

    @FXML
    private void handleLogin() {
        String selectedRole = roleComboBox.getValue();
        String username = usernameTextField.getText().trim();
        String password = passwordField.getText();

        if (selectedRole == null || selectedRole.isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Role Required", "Please select your role before signing in.");
            return;
        }
        if (username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Credentials Required", "Username and password cannot be empty.");
            return;
        }

        UserAccount account = accounts.get(selectedRole);
        if (!account.getUsername().equals(username) || !account.passwordMatches(password)) {
            showAlert(Alert.AlertType.ERROR, "Login Failed",
                    "The username or password does not match the selected role.");
            passwordField.clear();
            return;
        }

        try {
            EmbassySystemApplication.changeScene(account.getDashboardPath(), account.getDashboardTitle());
        } catch (IOException exception) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "The selected dashboard could not be opened.");
        }
    }

    @FXML
    private void handleClear() {
        roleComboBox.getSelectionModel().clearSelection();
        usernameTextField.clear();
        passwordField.clear();
        usernameTextField.requestFocus();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
