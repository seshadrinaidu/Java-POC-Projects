package com.CarRentalII.model;

public enum VehicleCategory {
    REGULAR("Regular"),
    LUXURY("Luxury"),
    ELECTRIC("Electric");

    private final String displayName;

    VehicleCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
