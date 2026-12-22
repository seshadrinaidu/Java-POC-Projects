package com.CarRentalI;

public class LuxuryCar extends Car {
    public static final double LUXURY_SECURITY_DEPOSIT = 5000.0;

    double chauffeurCharges;

    public LuxuryCar(int vehicleId, String brand, String model, double rentPerDay,
                     boolean availabilityStatus, int numberOfSeats, double chauffeurCharges) {
        super(vehicleId, brand, model, rentPerDay, availabilityStatus, numberOfSeats);
        this.chauffeurCharges = chauffeurCharges;
    }

    @Override
    double getDailyRate() {
        return rentPerDay + chauffeurCharges;
    }

    @Override
    double getSecurityDeposit() {
        return LUXURY_SECURITY_DEPOSIT;
    }

    @Override
    double calculateRent(int days) {
        return super.calculateRent(days) + (chauffeurCharges * days);
    }
}
