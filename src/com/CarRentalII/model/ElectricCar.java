package com.CarRentalII.model;

import com.CarRentalII.exception.RentalException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Electric car with battery range specification and optional per-day charging fee.
 */
public class ElectricCar extends Car {
    private final int rangeKm;
    private final BigDecimal chargingFeePerDay;

    public ElectricCar(int vehicleId,
                       String brand,
                       String model,
                       BigDecimal rentPerDay,
                       boolean available,
                       int numberOfSeats,
                       String transmission,
                       int rangeKm,
                       BigDecimal chargingFeePerDay) {
        super(vehicleId, brand, model, rentPerDay, available, numberOfSeats, "Electric", transmission);
        if (rangeKm <= 0) {
            throw new RentalException("Battery range must be greater than zero.");
        }
        if (chargingFeePerDay == null || chargingFeePerDay.signum() < 0) {
            throw new RentalException("Charging fee cannot be negative.");
        }
        this.rangeKm = rangeKm;
        this.chargingFeePerDay = chargingFeePerDay.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public VehicleCategory getCategory() {
        return VehicleCategory.ELECTRIC;
    }

    public int getRangeKm() {
        return rangeKm;
    }

    public BigDecimal getChargingFeePerDay() {
        return chargingFeePerDay;
    }

    @Override
    public BigDecimal getAdditionalDailyCharge() {
        return chargingFeePerDay;
    }

    @Override
    public String getAdditionalChargeLabel() {
        return "Charging Fee";
    }

    @Override
    public String getSpecsSummary() {
        return "EV (" + rangeKm + " km), " + getTransmission() + ", Charge: Rs. " + chargingFeePerDay + "/day";
    }
}
