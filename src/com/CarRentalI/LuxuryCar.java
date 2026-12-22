package com.CarRentalI;

public class LuxuryCar extends Car{
    double chauffeurCharges;

    public LuxuryCar(int vehicleId, String brand, String model, double rentPerDay, boolean availabilityStatus, int numberOfSeats,double chauffeurCharges) {
        super(vehicleId, brand, model, rentPerDay, availabilityStatus, numberOfSeats);

        this.chauffeurCharges = chauffeurCharges;

    }

    @Override
    double calculateRent(int days) {
        return super.calculateRent(days) + (chauffeurCharges*days);
    }
}
