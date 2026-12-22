package com.CarRentalI;

public class Vehicle {
    public static final double DEFAULT_SECURITY_DEPOSIT = 2000.0;

    int vehicleId;
    String brand;
    String model;
    double rentPerDay;
    boolean availabilityStatus;

    public Vehicle(int vehicleId, String brand, String model, double rentPerDay, boolean availabilityStatus) {
        this.vehicleId = vehicleId;
        this.brand = brand;
        this.model = model;
        this.rentPerDay = rentPerDay;
        this.availabilityStatus = availabilityStatus;
    }

    double getDailyRate() {
        return rentPerDay;
    }

    double getSecurityDeposit() {
        return DEFAULT_SECURITY_DEPOSIT;
    }

    double calculateRent(int days) {
        return days * rentPerDay;
    }
}
