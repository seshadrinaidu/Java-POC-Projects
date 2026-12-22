package com.CarRentalI;

import java.util.Scanner;

public class BookingService {

    Booking[] bookings = new Booking[50];
    int bookingCount = 0;
    private RentalService rentalService;

    public BookingService() {
    }

    public BookingService(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    // 1. Create and store a booking with GST, refundable security deposit, and invoice
    public void createBooking(Scanner scanner, CustomerService customerService, RentalService rentalService) {
        this.rentalService = rentalService;
        System.out.println("\n===== CREATE BOOKING =====");

        if (bookingCount >= bookings.length) {
            System.out.println("Booking storage is full!");
            return;
        }

        // Step 1: Validate Customer ID
        Integer customerId = readInt(scanner, "Enter Customer ID: ");
        if (customerId == null) {
            System.out.println("Invalid Customer ID! Please enter a numeric ID.");
            return;
        }

        Customer selectedCustomer = customerService.findCustomerById(customerId);
        if (selectedCustomer == null) {
            System.out.println("Customer not found with ID: " + customerId);
            return;
        }

        // Step 2: Validate Vehicle ID
        Integer vehicleId = readInt(scanner, "Enter Vehicle ID: ");
        if (vehicleId == null) {
            System.out.println("Invalid Vehicle ID! Please enter a numeric ID.");
            return;
        }

        Vehicle selectedVehicle = rentalService.findVehicleById(vehicleId);
        if (selectedVehicle == null) {
            System.out.println("Vehicle not found with ID: " + vehicleId);
            return;
        }

        // Step 3: Check Vehicle Availability
        if (!selectedVehicle.availabilityStatus) {
            System.out.println("Sorry, this vehicle is currently unavailable (already rented).");
            return;
        }

        // Step 4: Validate Rental Days
        Integer rentalDays = readInt(scanner, "Enter Number of Rental Days: ");
        if (rentalDays == null) {
            System.out.println("Invalid input! Rental days must be a number.");
            return;
        }
        if (rentalDays <= 0) {
            System.out.println("Invalid Rental Days! Must be at least 1 day.");
            return;
        }

        // Step 5: Create Booking (computes base rent, chauffeur charges, 18% GST, security deposit)
        Booking newBooking = new Booking(selectedCustomer, selectedVehicle, rentalDays);
        bookings[bookingCount++] = newBooking;

        // Step 6: Mark vehicle unavailable
        selectedVehicle.availabilityStatus = false;

        System.out.println("\nBooking Confirmed Successfully!");
        newBooking.printInvoice("BOOKING INVOICE RECEIPT");
    }

    // 2. Return a rented vehicle, calculate late fees, adjust security deposit, and print invoice
    public void returnVehicle(Scanner scanner) {
        System.out.println("\n===== RETURN VEHICLE =====");

        Integer bookingId = readInt(scanner, "Enter Booking ID: ");
        if (bookingId == null) {
            System.out.println("Invalid Booking ID! Please enter a numeric ID.");
            return;
        }

        Booking booking = findBookingById(bookingId);
        if (booking == null) {
            System.out.println("Booking not found with ID: " + bookingId);
            return;
        }

        if (!"Confirmed".equals(booking.bookingStatus)) {
            System.out.println("Booking #" + bookingId + " cannot be returned (Current Status: "
                    + booking.bookingStatus + ").");
            return;
        }

        Integer actualDays = readInt(scanner, "Enter Actual Days Used: ");
        if (actualDays == null) {
            System.out.println("Invalid input! Actual days must be a number.");
            return;
        }
        if (actualDays <= 0) {
            System.out.println("Invalid Actual Days! Must be at least 1 day.");
            return;
        }

        booking.completeReturn(actualDays);

        System.out.println("\nVehicle Returned Successfully! Vehicle is now available.");
        booking.printInvoice("RETURN INVOICE RECEIPT");
    }

    // 3. Cancel a confirmed booking with a 10% cancellation fee and release the vehicle
    public void cancelBooking(Scanner scanner) {
        System.out.println("\n===== CANCEL BOOKING =====");

        Integer bookingId = readInt(scanner, "Enter Booking ID: ");
        if (bookingId == null) {
            System.out.println("Invalid Booking ID! Please enter a numeric ID.");
            return;
        }

        Booking booking = findBookingById(bookingId);
        if (booking == null) {
            System.out.println("Booking not found with ID: " + bookingId);
            return;
        }

        if (!"Confirmed".equals(booking.bookingStatus)) {
            System.out.println("Booking #" + bookingId + " cannot be cancelled (Current Status: "
                    + booking.bookingStatus + ").");
            return;
        }

        booking.cancel();

        System.out.println("\nBooking Cancelled Successfully! Vehicle is now available.");
        booking.printInvoice("CANCELLATION RECEIPT");
    }

    // 4. Display total revenue and fleet/rental summary
    public void viewTotalRevenue() {
        int activeRentals = 0;
        int completedCount = 0;
        int cancelledCount = 0;
        double completedEarnings = 0.0;
        double cancelledEarnings = 0.0;
        double activeBookingValue = 0.0;

        for (int i = 0; i < bookingCount; i++) {
            Booking b = bookings[i];
            if (b == null) {
                continue;
            }
            if ("Confirmed".equals(b.bookingStatus)) {
                activeRentals++;
                activeBookingValue += b.totalAmount;
            } else if ("Completed".equals(b.bookingStatus)) {
                completedCount++;
                completedEarnings += b.finalPayableAmount;
            } else if ("Cancelled".equals(b.bookingStatus)) {
                cancelledCount++;
                cancelledEarnings += b.cancellationFee;
            }
        }

        double totalEarnings = Booking.round2(completedEarnings + cancelledEarnings);
        int totalCars = (rentalService != null) ? rentalService.vehicles.length : 0;
        int availableCars = (rentalService != null) ? rentalService.countAvailableVehicles() : 0;

        System.out.println("\n==========================================");
        System.out.println("       REVENUE & FLEET SUMMARY");
        System.out.println("==========================================");
        if (rentalService != null) {
            System.out.printf("%-26s : %d%n", "Total Vehicles", totalCars);
            System.out.printf("%-26s : %d%n", "Available Cars", availableCars);
        }
        System.out.printf("%-26s : %d%n", "Active Rentals (Confirmed)", activeRentals);
        System.out.printf("%-26s : %d%n", "Completed Bookings", completedCount);
        System.out.printf("%-26s : %d%n", "Cancelled Bookings", cancelledCount);
        System.out.println("------------------------------------------");
        System.out.printf("%-26s : Rs. %.2f%n", "Completed Earnings", Booking.round2(completedEarnings));
        System.out.printf("%-26s : Rs. %.2f%n", "Cancellation Fee Earnings", Booking.round2(cancelledEarnings));
        System.out.printf("%-26s : Rs. %.2f%n", "Total Revenue Earned", totalEarnings);
        System.out.printf("%-26s : Rs. %.2f%n", "Pending Active Value", Booking.round2(activeBookingValue));
        System.out.println("==========================================");
    }

    // 5. Search for a booking by Booking ID
    public Booking findBookingById(int bookingId) {
        for (int i = 0; i < bookingCount; i++) {
            if (bookings[i] != null && bookings[i].bookingId == bookingId) {
                return bookings[i];
            }
        }
        return null;
    }

    // 6. Display all booking records
    public void displayAllBookings() {
        if (bookingCount == 0) {
            System.out.println("No Bookings Found.");
            return;
        }
        System.out.println("\n===== ALL BOOKING RECORDS =====");
        for (int i = 0; i < bookingCount; i++) {
            bookings[i].displayBooking();
        }
    }

    private Integer readInt(Scanner scanner, String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
