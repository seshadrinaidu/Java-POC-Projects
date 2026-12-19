package com.CarRental;

public class Car extends Vehicle {
     int numberOfSeats;

    public Car(String brand, String model, double rentPerDay,int numberOfSeats) {
        super(brand, model, rentPerDay);
        this.numberOfSeats=numberOfSeats;
    }
    @Override
    double totalRent(int totalDays) {
        return super.totalRent(totalDays);
    }
}
