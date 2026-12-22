package com.CarRentalII.model;

import com.CarRentalII.exception.RentalException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Luxury car that includes a mandatory per-day chauffeur charge.
 */
public class LuxuryCar extends Car {
    private final BigDecimal chauffeurChargePerDay;

    public LuxuryCar(int vehicleId,
                     String brand,
                     String model,
                     BigDecimal rentPerDay,
                     boolean available,
                     int numberOfSeats,
                     String fuelType,
                     String transmission,
                     BigDecimal chauffeurChargePerDay) {
        super(vehicleId, brand, model, rentPerDay, available, numberOfSeats, fuelType, transmission);
        if (chauffeurChargePerDay == null || chauffeurChargePerDay.signum() < 0) {
            throw new RentalException("Chauffeur charge cannot be negative.");
        }
        this.chauffeurChargePerDay = chauffeurChargePerDay.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public VehicleCategory getCategory() {
        return VehicleCategory.LUXURY;
    }

    public BigDecimal getChauffeurChargePerDay() {
        return chauffeurChargePerDay;
    }

    @Override
    public BigDecimal getAdditionalDailyCharge() {
        return chauffeurChargePerDay;
    }

    @Override
    public String getAdditionalChargeLabel() {
        return "Chauffeur Charges";
    }

    @Override
    public String getSpecsSummary() {
        return super.getSpecsSummary() + ", Chauffeur: Rs. " + chauffeurChargePerDay + "/day";
    }
}
