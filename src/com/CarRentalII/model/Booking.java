package com.CarRentalII.model;

import com.CarRentalII.exception.RentalException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Rental booking record preserving a snapshot of vehicle pricing and rental dates.
 */
public class Booking {
    private final int bookingId;
    private final Customer customer;
    private final Vehicle vehicle;
    private final String vehicleDisplaySnapshot;
    private final BigDecimal dailyRateSnapshot;
    private final String extraChargeLabelSnapshot;
    private final LocalDate startDate;
    private final LocalDate expectedReturnDate;
    private final int rentalDays;
    private final PaymentMethod paymentMethod;

    private LocalDate actualReturnDate;
    private BookingStatus status;
    private PriceBreakdown priceBreakdown;

    public Booking(int bookingId,
                   Customer customer,
                   Vehicle vehicle,
                   LocalDate startDate,
                   int rentalDays,
                   PaymentMethod paymentMethod,
                   PriceBreakdown priceBreakdown) {
        if (bookingId <= 0) {
            throw new RentalException("Booking ID must be positive.");
        }
        if (rentalDays <= 0 || rentalDays > 365) {
            throw new RentalException("Rental days must be between 1 and 365.");
        }
        this.bookingId = bookingId;
        this.customer = Objects.requireNonNull(customer, "Customer cannot be null");
        this.vehicle = Objects.requireNonNull(vehicle, "Vehicle cannot be null");
        this.startDate = Objects.requireNonNull(startDate, "Start date cannot be null");
        this.rentalDays = rentalDays;
        this.expectedReturnDate = startDate.plusDays(rentalDays);
        this.paymentMethod = Objects.requireNonNull(paymentMethod, "Payment method cannot be null");
        this.priceBreakdown = Objects.requireNonNull(priceBreakdown, "Price breakdown cannot be null");
        this.vehicleDisplaySnapshot = vehicle.getFullName() + " (" + vehicle.getCategory().getDisplayName() + ")";
        this.dailyRateSnapshot = vehicle.getTotalDailyRate();
        this.extraChargeLabelSnapshot = vehicle.getAdditionalChargeLabel();
        this.status = BookingStatus.CONFIRMED;
    }

    public int getLateDays() {
        if (actualReturnDate == null || !actualReturnDate.isAfter(expectedReturnDate)) {
            return 0;
        }
        return Math.toIntExact(ChronoUnit.DAYS.between(expectedReturnDate, actualReturnDate));
    }

    public void markCompleted(LocalDate actualReturnDate, BigDecimal lateFee) {
        if (status != BookingStatus.CONFIRMED) {
            throw new RentalException("Only confirmed bookings can be completed.");
        }
        Objects.requireNonNull(actualReturnDate, "Actual return date cannot be null");
        if (actualReturnDate.isBefore(startDate)) {
            throw new RentalException("Return date cannot be before start date (" + startDate + ").");
        }
        this.actualReturnDate = actualReturnDate;
        this.priceBreakdown = this.priceBreakdown.withLateFee(lateFee);
        this.status = BookingStatus.COMPLETED;
    }

    public void markCancelled(BigDecimal cancellationFee) {
        if (status != BookingStatus.CONFIRMED) {
            throw new RentalException("Only confirmed bookings can be cancelled.");
        }
        this.priceBreakdown = this.priceBreakdown.withCancellationFee(cancellationFee);
        this.status = BookingStatus.CANCELLED;
    }

    public int getBookingId() {
        return bookingId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public String getVehicleDisplaySnapshot() {
        return vehicleDisplaySnapshot;
    }

    public BigDecimal getDailyRateSnapshot() {
        return dailyRateSnapshot;
    }

    public String getExtraChargeLabelSnapshot() {
        return extraChargeLabelSnapshot;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getExpectedReturnDate() {
        return expectedReturnDate;
    }

    public LocalDate getActualReturnDate() {
        return actualReturnDate;
    }

    public int getRentalDays() {
        return rentalDays;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public PriceBreakdown getPriceBreakdown() {
        return priceBreakdown;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Booking other)) return false;
        return bookingId == other.bookingId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookingId);
    }
}
