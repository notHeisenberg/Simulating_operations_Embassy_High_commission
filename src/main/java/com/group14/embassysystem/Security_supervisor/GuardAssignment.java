package com.group14.embassysystem.Security_supervisor;

/**
 * Model for one guard-post assignment in a selected time slot.
 */
public class GuardAssignment {
    private final Guard guard;
    private final String securityPost;
    private final String timeSlot;

    public GuardAssignment(Guard guard, String securityPost, String timeSlot) {
        this.guard = guard;
        this.securityPost = securityPost;
        this.timeSlot = timeSlot;
    }

    public Guard getGuard() {
        return guard;
    }

    public String getGuardId() {
        return guard.getGuardId();
    }

    public String getGuardName() {
        return guard.getFullName();
    }

    public String getSecurityPost() {
        return securityPost;
    }

    public String getTimeSlot() {
        return timeSlot;
    }
}
