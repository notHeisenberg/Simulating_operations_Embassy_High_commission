package com.group14.embassysystem.Security_supervisor;

/**
 * Represents a registered embassy vehicle.
 */
public class Vehicle {
    private final String registrationId;
    private final String vehicleType;

    public Vehicle(String registrationId, String vehicleType) {
        this.registrationId = registrationId;
        this.vehicleType = vehicleType;
    }

    public String getRegistrationId() {
        return registrationId;
    }

    public String getVehicleType() {
        return vehicleType;
    }
}
