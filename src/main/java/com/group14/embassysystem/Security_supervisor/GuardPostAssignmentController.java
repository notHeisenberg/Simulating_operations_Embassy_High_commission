package com.group14.embassysystem.Security_supervisor;

import com.group14.embassysystem.EmbassySystemApplication;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;

/**
 * Implements Security Supervisor Goal 1: assign and decline guard posts.
 */
public class GuardPostAssignmentController {
    private static final ObservableList<String> SECURITY_POSTS = FXCollections.observableArrayList(
            "Main Gate", "Visa Section", "Main Building", "Parking Area"
    );
    private static final ObservableList<String> TIME_SLOTS = FXCollections.observableArrayList(
            "08:00 - 12:00", "12:00 - 16:00", "16:00 - 20:00", "20:00 - 00:00"
    );

    @FXML
    private ComboBox<String> guardIdComboBox;
    @FXML
    private ComboBox<String> securityPostComboBox;
    @FXML
    private ComboBox<String> timeSlotComboBox;
    @FXML
    private TableView<GuardAssignment> assignmentTableView;
    @FXML
    private TableColumn<GuardAssignment, String> guardIdColumn;
    @FXML
    private TableColumn<GuardAssignment, String> guardNameColumn;
    @FXML
    private TableColumn<GuardAssignment, String> postColumn;
    @FXML
    private TableColumn<GuardAssignment, String> assignedTimeSlotColumn;
    @FXML
    private ComboBox<Guard> declineGuardComboBox;
    @FXML
    private ComboBox<String> declinePostComboBox;
    @FXML
    private ComboBox<String> declineTimeSlotComboBox;
    @FXML
    private Label assignmentStatusLabel;

    @FXML
    public void initialize() {
        guardIdComboBox.setItems(FXCollections.observableArrayList(
                SecurityDataStore.getGuards().stream().map(Guard::getGuardId).toList()));
        securityPostComboBox.setItems(SECURITY_POSTS);
        timeSlotComboBox.setItems(TIME_SLOTS);
        declineGuardComboBox.setItems(SecurityDataStore.getGuards());
        declinePostComboBox.setItems(SECURITY_POSTS);
        declineTimeSlotComboBox.setItems(TIME_SLOTS);

        guardIdColumn.setCellValueFactory(new PropertyValueFactory<>("guardId"));
        guardNameColumn.setCellValueFactory(new PropertyValueFactory<>("guardName"));
        postColumn.setCellValueFactory(new PropertyValueFactory<>("securityPost"));
        assignedTimeSlotColumn.setCellValueFactory(new PropertyValueFactory<>("timeSlot"));
        assignmentTableView.setItems(SecurityDataStore.getAssignments());
        assignmentTableView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, assignment) -> {
            if (assignment != null) {
                declineGuardComboBox.setValue(assignment.getGuard());
                declinePostComboBox.setValue(assignment.getSecurityPost());
                declineTimeSlotComboBox.setValue(assignment.getTimeSlot());
            }
        });
    }

    @FXML
    private void handleAssignGuardPost() {
        String enteredGuardId = guardIdComboBox.getValue();
        if (enteredGuardId == null) {
            showAlert(Alert.AlertType.WARNING, "Guard ID Required", "Select a Guard ID before assigning a post.");
            return;
        }

        Guard guard = SecurityDataStore.findGuardById(enteredGuardId);
        if (guard == null) {
            showAlert(Alert.AlertType.ERROR, "Invalid Guard ID",
                    "Invalid Guard ID. Please enter a valid Guard ID.");
            return;
        }

        String securityPost = securityPostComboBox.getValue();
        String timeSlot = timeSlotComboBox.getValue();
        if (securityPost == null || timeSlot == null) {
            showAlert(Alert.AlertType.WARNING, "Assignment Details Required",
                    "Select both a security post and a time slot.");
            return;
        }

        if (SecurityDataStore.isGuardAssignedInTimeSlot(guard, timeSlot)) {
            showAlert(Alert.AlertType.WARNING, "Guard Already Assigned",
                    "This guard is already assigned to a post during the selected time slot. Please select another guard.");
            return;
        }

        GuardAssignment assignment = new GuardAssignment(guard, securityPost, timeSlot);
        SecurityDataStore.getAssignments().add(assignment);
        assignmentTableView.getSelectionModel().select(assignment);
        assignmentStatusLabel.setText("Assigned " + guard + " to " + securityPost + " (" + timeSlot + ").");
        showAlert(Alert.AlertType.INFORMATION, "Guard Post Assigned",
                "Guard post assigned successfully.");
    }

    @FXML
    private void handleDeclineGuardPost() {
        Guard guard = declineGuardComboBox.getValue();
        String securityPost = declinePostComboBox.getValue();
        String timeSlot = declineTimeSlotComboBox.getValue();
        if (guard == null || securityPost == null || timeSlot == null) {
            showAlert(Alert.AlertType.WARNING, "Assignment Selection Required",
                    "Select a guard, security post, and time slot to decline an assignment.");
            return;
        }

        GuardAssignment assignment = SecurityDataStore.findAssignment(guard, securityPost, timeSlot);
        if (assignment == null) {
            showAlert(Alert.AlertType.INFORMATION, "No Matching Assignment",
                    "No matching guard assignment found.");
            return;
        }

        SecurityDataStore.getAssignments().remove(assignment);
        assignmentStatusLabel.setText("Assignment cancelled for " + guard + " at " + securityPost + ".");
        showAlert(Alert.AlertType.INFORMATION, "Guard Post Declined",
                "The guard post assignment was removed successfully.");
    }

    @FXML
    private void handleClearAssignment() {
        guardIdComboBox.getSelectionModel().clearSelection();
        securityPostComboBox.getSelectionModel().clearSelection();
        timeSlotComboBox.getSelectionModel().clearSelection();
        guardIdComboBox.requestFocus();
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

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
