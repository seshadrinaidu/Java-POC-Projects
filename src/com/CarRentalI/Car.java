package com.CarRentalI;

public class Car extends Vehicle {
    int numberOfSeats;

    public Car(int vehicleId, String brand, String model, double rentPerDay, boolean availabilityStatus, int numberOfSeats) {
        super(vehicleId, brand, model, rentPerDay, availabilityStatus);
        this.numberOfSeats = numberOfSeats;
    }

    @Override
    double calculateRent(int days) {
        return super.calculateRent(days);
    }
}
