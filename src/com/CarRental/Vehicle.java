package com.CarRental;

public class Vehicle {
    String brand;
    String model;
    double rentPerDay;

    public Vehicle(String brand, String model, double rentPerDay) {
        this.brand = brand;
        this.model = model;
        this.rentPerDay = rentPerDay;
    }
    double totalRent(int totalDays){
        return rentPerDay*totalDays;
    }
}
