package com.CarRentalII.model;

import com.CarRentalII.exception.RentalException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Abstract base class for all rentable vehicles in the fleet.
 */
public abstract class Vehicle {
    private final int vehicleId;
    private final String brand;
    private final String model;
    private BigDecimal rentPerDay;
    private boolean available;

    protected Vehicle(int vehicleId, String brand, String model, BigDecimal rentPerDay, boolean available) {
        if (vehicleId <= 0) {
            throw new RentalException("Vehicle ID must be positive.");
        }
        this.vehicleId = vehicleId;
        this.brand = requireNonBlank(brand, "Brand");
        this.model = requireNonBlank(model, "Model");
        this.rentPerDay = validateAndScaleRent(rentPerDay);
        this.available = available;
    }

    public abstract VehicleCategory getCategory();

    public abstract int getSeats();

    /**
     * Per-day additional charges beyond base rent (e.g., chauffeur or charging fees).
     */
    public BigDecimal getAdditionalDailyCharge() {
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Label describing what {@link #getAdditionalDailyCharge()} represents.
     */
    public String getAdditionalChargeLabel() {
        return "Extra Charges";
    }

    /**
     * Human-readable summary of subtype-specific attributes for table/detail display.
     */
    public abstract String getSpecsSummary();

    public BigDecimal getTotalDailyRate() {
        return rentPerDay.add(getAdditionalDailyCharge()).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateBaseRent(int days) {
        validateDays(days);
        return rentPerDay.multiply(BigDecimal.valueOf(days)).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateExtraCharges(int days) {
        validateDays(days);
        return getAdditionalDailyCharge().multiply(BigDecimal.valueOf(days)).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateRent(int days) {
        return calculateBaseRent(days).add(calculateExtraCharges(days)).setScale(2, RoundingMode.HALF_UP);
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public BigDecimal getRentPerDay() {
        return rentPerDay;
    }

    public void setRentPerDay(BigDecimal rentPerDay) {
        this.rentPerDay = validateAndScaleRent(rentPerDay);
    }

    private static BigDecimal validateAndScaleRent(BigDecimal rentPerDay) {
        if (rentPerDay == null || rentPerDay.signum() <= 0) {
            throw new RentalException("Rent per day must be greater than zero.");
        }
        return rentPerDay.setScale(2, RoundingMode.HALF_UP);
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getFullName() {
        return brand + " " + model;
    }

    private static void validateDays(int days) {
        if (days <= 0) {
            throw new RentalException("Rental days must be at least 1.");
        }
    }

    protected static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new RentalException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehicle other)) return false;
        return vehicleId == other.vehicleId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(vehicleId);
    }
}
