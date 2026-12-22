package com.CarRentalII.model;

import com.CarRentalII.exception.RentalException;

import java.math.BigDecimal;

/**
 * Standard passenger car.
 */
public class Car extends Vehicle {
    private final int numberOfSeats;
    private final String fuelType;
    private final String transmission;

    public Car(int vehicleId,
               String brand,
               String model,
               BigDecimal rentPerDay,
               boolean available,
               int numberOfSeats,
               String fuelType,
               String transmission) {
        super(vehicleId, brand, model, rentPerDay, available);
        if (numberOfSeats < 2 || numberOfSeats > 15) {
            throw new RentalException("Number of seats must be between 2 and 15.");
        }
        this.numberOfSeats = numberOfSeats;
        this.fuelType = requireNonBlank(fuelType, "Fuel type");
        this.transmission = requireNonBlank(transmission, "Transmission");
    }

    @Override
    public VehicleCategory getCategory() {
        return VehicleCategory.REGULAR;
    }

    @Override
    public int getSeats() {
        return numberOfSeats;
    }

    public String getFuelType() {
        return fuelType;
    }

    public String getTransmission() {
        return transmission;
    }

    @Override
    public String getSpecsSummary() {
        return fuelType + ", " + transmission;
    }
}
