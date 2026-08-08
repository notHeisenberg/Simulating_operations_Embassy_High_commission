package com.group14.embassysystem.Finance_Officer;

/**
 * Model for a calculated travelling-expense request.
 */
public class TravelExpense {
    private final double approvedBudget;
    private final String vehicle;
    private final int supplyCount;
    private final double travelCost;
    private final double supplyCost;
    private final double totalExpense;

    public TravelExpense(double approvedBudget, String vehicle, int supplyCount,
                         double travelCost, double supplyCost) {
        this.approvedBudget = approvedBudget;
        this.vehicle = vehicle;
        this.supplyCount = supplyCount;
        this.travelCost = travelCost;
        this.supplyCost = supplyCost;
        this.totalExpense = travelCost + supplyCost;
    }

    public double getApprovedBudget() {
        return approvedBudget;
    }

    public String getVehicle() {
        return vehicle;
    }

    public int getSupplyCount() {
        return supplyCount;
    }

    public double getTravelCost() {
        return travelCost;
    }

    public double getSupplyCost() {
        return supplyCost;
    }

    public double getTotalExpense() {
        return totalExpense;
    }

    public String getApprovalStatus() {
        return totalExpense <= approvedBudget ? "Traveling Approved" : "Traveling Not Approved";
    }
}
