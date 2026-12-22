package com.CarRentalI;

public class Vehicle {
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

    double calculateRent(int days){
     return days*rentPerDay;
    }


}
