package com.group14.embassysystem.Security_supervisor;

/**
 * Represents a registered vehicle driver.
 */
public class Driver {
    private final String driverId;
    private final String fullName;

    public Driver(String driverId, String fullName) {
        this.driverId = driverId;
        this.fullName = fullName;
    }

    public String getDriverId() {
        return driverId;
    }

    public String getFullName() {
        return fullName;
    }

    @Override
    public String toString() {
        return driverId + " - " + fullName;
    }
}
