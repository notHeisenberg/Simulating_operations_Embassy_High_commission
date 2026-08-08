package com.group14.embassysystem.Security_supervisor;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;

/**
 * Temporary in-memory guard and assignment data for Security Supervisor goals.
 */
public final class SecurityDataStore {
    public static final String SUPERVISOR_USER_ID = "SS001";
    private static final ObservableList<Guard> guards = FXCollections.observableArrayList(
            new Guard("G101", "Amina Rahman"),
            new Guard("G102", "Karim Hasan"),
            new Guard("G103", "Nabila Islam"),
            new Guard("G104", "Sohan Ahmed")
    );
    private static final ObservableList<GuardAssignment> assignments = FXCollections.observableArrayList();
    private static final ObservableList<Vehicle> vehicles = FXCollections.observableArrayList(
            new Vehicle("DHA-1254", "Sedan"),
            new Vehicle("DHA-7788", "Security Van"),
            new Vehicle("DHA-4421", "Delivery Truck")
    );
    private static final ObservableList<Driver> drivers = FXCollections.observableArrayList(
            new Driver("D201", "Mizanur Rahman"),
            new Driver("D202", "Farzana Akter"),
            new Driver("D203", "Imran Hossain")
    );
    private static final ObservableList<VehicleSecurityRecord> vehicleSecurityRecords = FXCollections.observableArrayList();
    private static final ObservableList<SecurityContact> messageContacts = FXCollections.observableArrayList(
            new SecurityContact("F001", "finance.officer", "Finance Officer"),
            new SecurityContact("G101", "amina.rahman", "Security Guard"),
            new SecurityContact("G102", "karim.hasan", "Security Guard"),
            new SecurityContact("G103", "nabila.islam", "Security Guard"),
            new SecurityContact("G104", "sohan.ahmed", "Security Guard")
    );
    private static final ObservableList<SecurityMessage> messages = FXCollections.observableArrayList(
            new SecurityMessage("F001", SUPERVISOR_USER_ID,
                    "Please confirm the escort arrangement for the finance transfer."),
            new SecurityMessage("G101", SUPERVISOR_USER_ID,
                    "A visitor at the main gate needs a security decision."),
            new SecurityMessage(SUPERVISOR_USER_ID, "G102",
                    "Please complete the vehicle inspection log before your shift ends.")
    );

    private SecurityDataStore() {
    }

    public static ObservableList<Guard> getGuards() {
        return guards;
    }

    public static ObservableList<GuardAssignment> getAssignments() {
        return assignments;
    }

    public static ObservableList<Vehicle> getVehicles() {
        return vehicles;
    }

    public static ObservableList<Driver> getDrivers() {
        return drivers;
    }

    public static ObservableList<VehicleSecurityRecord> getVehicleSecurityRecords() {
        return vehicleSecurityRecords;
    }

    public static ObservableList<SecurityContact> getMessageContacts() {
        return messageContacts;
    }

    public static ObservableList<SecurityMessage> getMessages() {
        return messages;
    }

    public static List<SecurityMessage> getMessagesForContact(SecurityContact contact) {
        return messages.stream()
                .filter(message -> message.getSenderId().equals(contact.getUserId())
                        || message.getRecipientId().equals(contact.getUserId()))
                .toList();
    }

    public static Guard findGuardById(String guardId) {
        return guards.stream()
                .filter(guard -> guard.getGuardId().equalsIgnoreCase(guardId.trim()))
                .findFirst()
                .orElse(null);
    }

    public static boolean isGuardAssignedInTimeSlot(Guard guard, String timeSlot) {
        return assignments.stream().anyMatch(assignment -> assignment.getGuardId().equals(guard.getGuardId())
                && assignment.getTimeSlot().equals(timeSlot));
    }

    public static GuardAssignment findAssignment(Guard guard, String securityPost, String timeSlot) {
        return assignments.stream()
                .filter(assignment -> assignment.getGuardId().equals(guard.getGuardId()))
                .filter(assignment -> assignment.getSecurityPost().equals(securityPost))
                .filter(assignment -> assignment.getTimeSlot().equals(timeSlot))
                .findFirst()
                .orElse(null);
    }

    public static Vehicle findVehicleByRegistrationId(String registrationId) {
        return vehicles.stream()
                .filter(vehicle -> vehicle.getRegistrationId().equals(registrationId))
                .findFirst()
                .orElse(null);
    }
}
