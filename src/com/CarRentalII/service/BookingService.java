package com.CarRentalII.service;

import com.CarRentalII.exception.RentalException;
import com.CarRentalII.model.Booking;
import com.CarRentalII.model.BookingStatus;
import com.CarRentalII.model.Customer;
import com.CarRentalII.model.PaymentMethod;
import com.CarRentalII.model.PriceBreakdown;
import com.CarRentalII.model.Vehicle;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Handles the complete booking lifecycle: creation, vehicle return, cancellation,
 * history queries, and summary reporting.
 */
public class BookingService {
    private final Map<Integer, Booking> bookings = new LinkedHashMap<>();
    private final AtomicInteger idSequence = new AtomicInteger(5001);
    private final CustomerService customerService;
    private final RentalService rentalService;

    public BookingService(CustomerService customerService, RentalService rentalService) {
        this.customerService = customerService;
        this.rentalService = rentalService;
    }

    public Booking createBooking(int customerId,
                                 int vehicleId,
                                 LocalDate startDate,
                                 int rentalDays,
                                 PaymentMethod paymentMethod) {
        Customer customer = customerService.getByIdOrThrow(customerId);
        Vehicle vehicle = rentalService.getByIdOrThrow(vehicleId);

        if (!vehicle.isAvailable()) {
            throw new RentalException(
                    "Vehicle ID " + vehicleId + " (" + vehicle.getFullName() + ") is currently rented.");
        }
        if (startDate == null || startDate.isBefore(LocalDate.now())) {
            throw new RentalException("Start date cannot be in the past.");
        }
        if (rentalDays <= 0 || rentalDays > 365) {
            throw new RentalException("Rental days must be between 1 and 365.");
        }
        if (paymentMethod == null) {
            throw new RentalException("Please select a valid payment method.");
        }

        PriceBreakdown breakdown = PricingPolicy.calculateInitialPrice(vehicle, rentalDays);
        int bookingId = idSequence.getAndIncrement();
        Booking booking = new Booking(bookingId, customer, vehicle, startDate, rentalDays, paymentMethod, breakdown);

        bookings.put(bookingId, booking);
        vehicle.setAvailable(false);
        return booking;
    }

    public Booking returnVehicle(int bookingId, LocalDate actualReturnDate) {
        Booking booking = getByIdOrThrow(bookingId);
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new RentalException(
                    "Booking #" + bookingId + " cannot be returned (current status: "
                            + booking.getStatus().getDisplayName() + ").");
        }
        if (actualReturnDate == null) {
            actualReturnDate = LocalDate.now();
        }
        if (actualReturnDate.isBefore(booking.getStartDate())) {
            throw new RentalException(
                    "Actual return date cannot be before start date (" + booking.getStartDate() + ").");
        }

        long overdue = ChronoUnit.DAYS.between(booking.getExpectedReturnDate(), actualReturnDate);
        int lateDays = overdue > 0 ? Math.toIntExact(overdue) : 0;
        BigDecimal lateFee = PricingPolicy.calculateLateFee(booking.getDailyRateSnapshot(), lateDays);

        booking.markCompleted(actualReturnDate, lateFee);
        booking.getVehicle().setAvailable(true);
        return booking;
    }

    public Booking cancelBooking(int bookingId, LocalDate cancellationDate) {
        Booking booking = getByIdOrThrow(bookingId);
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new RentalException(
                    "Booking #" + bookingId + " cannot be cancelled (current status: "
                            + booking.getStatus().getDisplayName() + ").");
        }
        LocalDate effectiveDate = cancellationDate == null ? LocalDate.now() : cancellationDate;
        BigDecimal cancellationFee = PricingPolicy.calculateCancellationFee(booking, effectiveDate);

        booking.markCancelled(cancellationFee);
        booking.getVehicle().setAvailable(true);
        return booking;
    }

    public Optional<Booking> findById(int bookingId) {
        return Optional.ofNullable(bookings.get(bookingId));
    }

    public Booking getByIdOrThrow(int bookingId) {
        Booking booking = bookings.get(bookingId);
        if (booking == null) {
            throw new RentalException("Booking not found with ID: " + bookingId);
        }
        return booking;
    }

    public List<Booking> getAllBookings() {
        return List.copyOf(bookings.values());
    }

    public List<Booking> getActiveBookings() {
        return bookings.values().stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED)
                .toList();
    }

    public List<Booking> getBookingsByCustomer(int customerId) {
        customerService.getByIdOrThrow(customerId);
        return bookings.values().stream()
                .filter(b -> b.getCustomer().getCustomerId() == customerId)
                .toList();
    }

    public RentalReport generateReport() {
        int totalVehicles = rentalService.getTotalCount();
        long availableVehicles = rentalService.getAvailableCount();
        long rentedVehicles = totalVehicles - availableVehicles;

        long confirmedCount = 0;
        long completedCount = 0;
        long cancelledCount = 0;
        BigDecimal activeBookingValue = BigDecimal.ZERO;
        BigDecimal completedRevenue = BigDecimal.ZERO;
        BigDecimal cancellationFeeRevenue = BigDecimal.ZERO;

        for (Booking booking : bookings.values()) {
            PriceBreakdown price = booking.getPriceBreakdown();
            switch (booking.getStatus()) {
                case CONFIRMED -> {
                    confirmedCount++;
                    activeBookingValue = activeBookingValue.add(price.totalAmount());
                }
                case COMPLETED -> {
                    completedCount++;
                    completedRevenue = completedRevenue.add(price.totalAmount());
                }
                case CANCELLED -> {
                    cancelledCount++;
                    cancellationFeeRevenue = cancellationFeeRevenue.add(price.cancellationFee());
                }
            }
        }

        BigDecimal totalEarned = completedRevenue.add(cancellationFeeRevenue).setScale(2, RoundingMode.HALF_UP);
        return new RentalReport(
                totalVehicles,
                availableVehicles,
                rentedVehicles,
                customerService.getTotalCount(),
                bookings.size(),
                confirmedCount,
                completedCount,
                cancelledCount,
                activeBookingValue.setScale(2, RoundingMode.HALF_UP),
                completedRevenue.setScale(2, RoundingMode.HALF_UP),
                cancellationFeeRevenue.setScale(2, RoundingMode.HALF_UP),
                totalEarned
        );
    }

    public record RentalReport(
            int totalVehicles,
            long availableVehicles,
            long rentedVehicles,
            int totalCustomers,
            int totalBookings,
            long confirmedBookings,
            long completedBookings,
            long cancelledBookings,
            BigDecimal activeBookingValue,
            BigDecimal completedRevenue,
            BigDecimal cancellationFeeRevenue,
            BigDecimal totalEarnedRevenue
    ) {
    }
}
