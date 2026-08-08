package com.group14.embassysystem.Security_supervisor;

import com.group14.embassysystem.EmbassySystemApplication;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.io.IOException;

/**
 * Implements Security Supervisor Goal 3: respond to security-incident messages.
 */
public class SecurityMessagesController {
    private SecurityContact selectedContact;

    @FXML
    private TableView<SecurityContact> contactTableView;
    @FXML
    private TableColumn<SecurityContact, String> contactIdColumn;
    @FXML
    private TableColumn<SecurityContact, String> usernameColumn;
    @FXML
    private TableColumn<SecurityContact, String> contactRoleColumn;
    @FXML
    private Label selectedContactLabel;
    @FXML
    private ListView<SecurityMessage> messageHistoryListView;
    @FXML
    private TextField messageTextField;
    @FXML
    private Label messageStatusLabel;

    @FXML
    public void initialize() {
        contactIdColumn.setCellValueFactory(new PropertyValueFactory<>("userId"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        contactRoleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        contactTableView.setItems(SecurityDataStore.getMessageContacts());
        contactTableView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, contact) -> {
            if (contact != null) {
                displayMessageHistory(contact);
            }
        });

        messageHistoryListView.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(SecurityMessage message, boolean empty) {
                super.updateItem(message, empty);
                if (empty || message == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                Label messageBubble = new Label(message.getContent());
                messageBubble.setWrapText(true);
                messageBubble.setMaxWidth(450);
                messageBubble.setPadding(new Insets(8));
                messageBubble.setStyle(message.isSentBySupervisor()
                        ? "-fx-background-color: #cfe8ff; -fx-background-radius: 8;"
                        : "-fx-background-color: #eeeeee; -fx-background-radius: 8;");
                HBox messageRow = new HBox(messageBubble);
                messageRow.setPadding(new Insets(4, 8, 4, 8));
                messageRow.setAlignment(message.isSentBySupervisor() ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
                setGraphic(messageRow);
            }
        });
    }

    @FXML
    private void handleSendMessage() {
        if (selectedContact == null) {
            showAlert(Alert.AlertType.WARNING, "Contact Required",
                    "Select a Finance Officer or Security Guard before sending a response.");
            return;
        }

        String messageText = messageTextField.getText().trim();
        if (messageText.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Message Required", "The message field cannot be empty.");
            return;
        }

        SecurityMessage message = new SecurityMessage(SecurityDataStore.SUPERVISOR_USER_ID,
                selectedContact.getUserId(), messageText);
        SecurityDataStore.getMessages().add(message);
        messageHistoryListView.getItems().add(message);
        messageHistoryListView.scrollTo(message);
        messageTextField.clear();
        messageStatusLabel.setText("Message sent to " + selectedContact.getUsername() + ".");
        showAlert(Alert.AlertType.INFORMATION, "Message Sent", "Your response was sent and stored successfully.");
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

    private void displayMessageHistory(SecurityContact contact) {
        selectedContact = contact;
        selectedContactLabel.setText("Message history with " + contact.getUsername() + " (" + contact.getUserId() + ")");
        messageHistoryListView.setItems(FXCollections.observableArrayList(
                SecurityDataStore.getMessagesForContact(contact)));
        if (!messageHistoryListView.getItems().isEmpty()) {
            messageHistoryListView.scrollTo(messageHistoryListView.getItems().size() - 1);
        }
        messageStatusLabel.setText("");
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
