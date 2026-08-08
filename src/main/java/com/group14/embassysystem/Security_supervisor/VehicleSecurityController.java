package com.group14.embassysystem.Security_supervisor;

import com.group14.embassysystem.EmbassySystemApplication;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;

/**
 * Implements Security Supervisor Goal 2: manage and authorize vehicle security.
 */
public class VehicleSecurityController {
    private VehicleSecurityRecord currentRecord;

    @FXML
    private ComboBox<String> registrationIdComboBox;
    @FXML
    private ComboBox<String> vehicleTypeComboBox;
    @FXML
    private ComboBox<Driver> driverComboBox;
    @FXML
    private ComboBox<String> entryTimeComboBox;
    @FXML
    private ComboBox<Guard> checkedByGuardComboBox;
    @FXML
    private Label vehicleAssignmentStatusLabel;
    @FXML
    private Label entryTimeStatusLabel;
    @FXML
    private Label checkedByStatusLabel;
    @FXML
    private Label authorizationStatusLabel;
    @FXML
    private TableView<VehicleSecurityRecord> vehicleSecurityTableView;
    @FXML
    private TableColumn<VehicleSecurityRecord, String> registrationIdColumn;
    @FXML
    private TableColumn<VehicleSecurityRecord, String> vehicleTypeColumn;
    @FXML
    private TableColumn<VehicleSecurityRecord, String> driverColumn;
    @FXML
    private TableColumn<VehicleSecurityRecord, String> entryTimeColumn;
    @FXML
    private TableColumn<VehicleSecurityRecord, String> checkedByColumn;
    @FXML
    private TableColumn<VehicleSecurityRecord, String> authorizationColumn;

    @FXML
    public void initialize() {
        registrationIdComboBox.setItems(FXCollections.observableArrayList(
                SecurityDataStore.getVehicles().stream().map(Vehicle::getRegistrationId).toList()));
        vehicleTypeComboBox.setItems(FXCollections.observableArrayList(
                SecurityDataStore.getVehicles().stream().map(Vehicle::getVehicleType).distinct().toList()));
        driverComboBox.setItems(SecurityDataStore.getDrivers());
        entryTimeComboBox.setItems(FXCollections.observableArrayList(
                "08:00", "10:00", "12:00", "14:00", "16:00", "18:00", "20:00"));
        checkedByGuardComboBox.setItems(SecurityDataStore.getGuards());

        registrationIdColumn.setCellValueFactory(new PropertyValueFactory<>("registrationId"));
        vehicleTypeColumn.setCellValueFactory(new PropertyValueFactory<>("vehicleType"));
        driverColumn.setCellValueFactory(new PropertyValueFactory<>("driverName"));
        entryTimeColumn.setCellValueFactory(new PropertyValueFactory<>("entryTime"));
        checkedByColumn.setCellValueFactory(new PropertyValueFactory<>("checkedByGuardId"));
        authorizationColumn.setCellValueFactory(new PropertyValueFactory<>("authorizationStatus"));
        vehicleSecurityTableView.setItems(SecurityDataStore.getVehicleSecurityRecords());
    }

    @FXML
    private void handleAssignVehicleSecurity() {
        String registrationId = registrationIdComboBox.getValue();
        String selectedVehicleType = vehicleTypeComboBox.getValue();
        Driver driver = driverComboBox.getValue();
        Vehicle vehicle = registrationId == null ? null : SecurityDataStore.findVehicleByRegistrationId(registrationId);

        if (vehicle == null || driver == null) {
            showAlert(Alert.AlertType.ERROR, "Invalid Vehicle or Driver",
                    "Invalid Vehicle Registration ID or Driver ID.");
            return;
        }
        if (selectedVehicleType == null) {
            showAlert(Alert.AlertType.WARNING, "Vehicle Type Required", "Select the vehicle type.");
            return;
        }
        if (!vehicle.getVehicleType().equals(selectedVehicleType)) {
            showAlert(Alert.AlertType.ERROR, "Vehicle Type Mismatch",
                    "The selected vehicle type does not match the registered vehicle.");
            return;
        }

        currentRecord = new VehicleSecurityRecord(vehicle, driver);
        entryTimeComboBox.getSelectionModel().clearSelection();
        checkedByGuardComboBox.getSelectionModel().clearSelection();
        entryTimeStatusLabel.setText("");
        checkedByStatusLabel.setText("");
        authorizationStatusLabel.setText("");
        vehicleAssignmentStatusLabel.setText("Vehicle assignment successful: " + registrationId
                + " assigned to driver " + driver + ".");
        showAlert(Alert.AlertType.INFORMATION, "Vehicle Assignment Successful",
                "Vehicle security information has been recorded. Continue with entry time and guard check.");
    }

    @FXML
    private void handleRecordEntryTime() {
        if (!hasCurrentRecord()) {
            return;
        }

        String entryTime = entryTimeComboBox.getValue();
        if (entryTime == null) {
            showAlert(Alert.AlertType.WARNING, "Entry Time Required", "Select an entry time slot.");
            return;
        }

        currentRecord.setEntryTime(entryTime);
        entryTimeStatusLabel.setText("Vehicle entry time recorded: " + entryTime);
        showAlert(Alert.AlertType.INFORMATION, "Entry Time Recorded", "Vehicle entry time has been recorded.");
    }

    @FXML
    private void handleRecordCheckedBy() {
        if (!hasCurrentRecord()) {
            return;
        }

        Guard guard = checkedByGuardComboBox.getValue();
        if (guard == null || !SecurityDataStore.getGuards().contains(guard)) {
            showAlert(Alert.AlertType.WARNING, "Valid Guard Required", "Select a valid Security Guard ID.");
            return;
        }

        currentRecord.setCheckedBy(guard);
        checkedByStatusLabel.setText("Vehicle checked by: " + guard);
        showAlert(Alert.AlertType.INFORMATION, "Checking Guard Recorded", "The selected security guard has been recorded.");
    }

    @FXML
    private void handleVerifyAuthorization() {
        if (!hasCurrentRecord()) {
            return;
        }

        if (currentRecord.getEntryTime() == null || currentRecord.getCheckedBy() == null) {
            currentRecord.setAuthorizationStatus("Vehicle Not Authorized");
            addCurrentRecordToTable();
            authorizationStatusLabel.setText("Vehicle Not Authorized - entry time and checking guard are required.");
            showAlert(Alert.AlertType.WARNING, "Vehicle Not Authorized",
                    "Record a valid entry time and checking guard before authorizing the vehicle.");
            return;
        }

        currentRecord.setAuthorizationStatus("Vehicle Authorized");
        addCurrentRecordToTable();
        authorizationStatusLabel.setText("Vehicle Authorized - all vehicle-security checks are valid.");
        showAlert(Alert.AlertType.INFORMATION, "Vehicle Authorized",
                "The vehicle is authorized for entry.");
    }

    @FXML
    private void handleClearForm() {
        currentRecord = null;
        registrationIdComboBox.getSelectionModel().clearSelection();
        vehicleTypeComboBox.getSelectionModel().clearSelection();
        driverComboBox.getSelectionModel().clearSelection();
        entryTimeComboBox.getSelectionModel().clearSelection();
        checkedByGuardComboBox.getSelectionModel().clearSelection();
        vehicleAssignmentStatusLabel.setText("");
        entryTimeStatusLabel.setText("");
        checkedByStatusLabel.setText("");
        authorizationStatusLabel.setText("");
    }

    @FXML
    private void handleBackToDashboard() {
        try {
            EmbassySystemApplication.changeScene(
                    "/com/group14/embassysystem/Security_supervisor/SecuritySupervisorDashboard.fxml",
                    "Embassy System - Security Supervisor");
        } catch (IOException exception) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "The Security Supervisor dashboard could not be opened.");
        }
    }

    private boolean hasCurrentRecord() {
        if (currentRecord == null) {
            showAlert(Alert.AlertType.WARNING, "Vehicle Assignment Required",
                    "First assign valid vehicle and driver information.");
            return false;
        }
        return true;
    }

    private void addCurrentRecordToTable() {
        if (!SecurityDataStore.getVehicleSecurityRecords().contains(currentRecord)) {
            SecurityDataStore.getVehicleSecurityRecords().add(currentRecord);
        }
        vehicleSecurityTableView.refresh();
        vehicleSecurityTableView.getSelectionModel().select(currentRecord);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
