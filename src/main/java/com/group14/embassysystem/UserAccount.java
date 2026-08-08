package com.group14.embassysystem;

/**
 * Represents one temporary in-memory account used by the login screen.
 */
public class UserAccount {
    private final String role;
    private final String username;
    private final String password;
    private final String dashboardPath;
    private final String dashboardTitle;

    public UserAccount(String role, String username, String password, String dashboardPath, String dashboardTitle) {
        this.role = role;
        this.username = username;
        this.password = password;
        this.dashboardPath = dashboardPath;
        this.dashboardTitle = dashboardTitle;
    }

    public String getRole() {
        return role;
    }

    public String getUsername() {
        return username;
    }

    public String getDashboardPath() {
        return dashboardPath;
    }

    public String getDashboardTitle() {
        return dashboardTitle;
    }

    public boolean passwordMatches(String enteredPassword) {
        return password.equals(enteredPassword);
    }
}
