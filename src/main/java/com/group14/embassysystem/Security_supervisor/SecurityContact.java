package com.group14.embassysystem.Security_supervisor;

/**
 * A Finance Officer or Security Guard available to message the supervisor.
 */
public class SecurityContact {
    private final String userId;
    private final String username;
    private final String role;

    public SecurityContact(String userId, String username, String role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }
}
