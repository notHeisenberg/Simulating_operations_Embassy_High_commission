package com.group14.embassysystem.Security_supervisor;

/**
 * Model for the vehicle-security checks completed by the supervisor.
 */
public class VehicleSecurityRecord {
    private final Vehicle vehicle;
    private final Driver driver;
    private String entryTime;
    private Guard checkedBy;
    private String authorizationStatus = "Pending Authorization";

    public VehicleSecurityRecord(Vehicle vehicle, Driver driver) {
        this.vehicle = vehicle;
        this.driver = driver;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public String getRegistrationId() {
        return vehicle.getRegistrationId();
    }

    public String getVehicleType() {
        return vehicle.getVehicleType();
    }

    public String getDriverId() {
        return driver.getDriverId();
    }

    public String getDriverName() {
        return driver.getFullName();
    }

    public String getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(String entryTime) {
        this.entryTime = entryTime;
    }

    public Guard getCheckedBy() {
        return checkedBy;
    }

    public String getCheckedByGuardId() {
        return checkedBy == null ? "Not recorded" : checkedBy.getGuardId();
    }

    public void setCheckedBy(Guard checkedBy) {
        this.checkedBy = checkedBy;
    }

    public String getAuthorizationStatus() {
        return authorizationStatus;
    }

    public void setAuthorizationStatus(String authorizationStatus) {
        this.authorizationStatus = authorizationStatus;
    }
}
