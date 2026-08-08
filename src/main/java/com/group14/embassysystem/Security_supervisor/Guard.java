package com.group14.embassysystem.Security_supervisor;

/**
 * Represents a security guard available for post assignment.
 */
public class Guard {
    private final String guardId;
    private final String fullName;

    public Guard(String guardId, String fullName) {
        this.guardId = guardId;
        this.fullName = fullName;
    }

    public String getGuardId() {
        return guardId;
    }

    public String getFullName() {
        return fullName;
    }

    @Override
    public String toString() {
        return guardId + " - " + fullName;
    }
}
