package com.CarRentalI;

import java.util.Scanner;

public class BookingService {

    Booking[] bookings = new Booking[50];
    int bookingCount = 0;

    // 1. Create and store a booking with full validation
    public void createBooking(Scanner scanner, CustomerService customerService, RentalService rentalService) {
        System.out.println("\n===== CREATE BOOKING =====");

        if (bookingCount >= bookings.length) {
            System.out.println("Booking storage is full!");
            return;
        }

        // Step 1: Validate Customer ID
        System.out.print("Enter Customer ID: ");
        if (!scanner.hasNextInt()) {
            System.out.println("Invalid Customer ID! Please enter a numeric ID.");
            scanner.next();
            return;
        }
        int customerId = scanner.nextInt();
        scanner.nextLine(); // Clear buffer

        Customer selectedCustomer = customerService.findCustomerById(customerId);
        if (selectedCustomer == null) {
            System.out.println("Customer not found with ID: " + customerId);
            return;
        }

        // Step 2: Validate Vehicle ID
        System.out.print("Enter Vehicle ID: ");
        if (!scanner.hasNextInt()) {
            System.out.println("Invalid Vehicle ID! Please enter a numeric ID.");
            scanner.next();
            return;
        }
        int vehicleId = scanner.nextInt();
        scanner.nextLine(); // Clear buffer

        Vehicle selectedVehicle = null;
        for (Vehicle v : rentalService.vehicles) {
            if (v != null && v.vehicleId == vehicleId) {
                selectedVehicle = v;
                break;
            }
        }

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
        System.out.print("Enter Number of Rental Days: ");
        if (!scanner.hasNextInt()) {
            System.out.println("Invalid input! Rental days must be a number.");
            scanner.next();
            return;
        }
        int rentalDays = scanner.nextInt();
        scanner.nextLine(); // Clear buffer

        if (rentalDays <= 0) {
            System.out.println("Invalid Rental Days! Must be at least 1 day.");
            return;
        }

        // Step 5: Calculate Total Rental Cost (including chauffeur charges for LuxuryCar)
        double totalAmount = selectedVehicle.calculateRent(rentalDays);

        // Step 6 & 7: Create Booking object and store it in the array
        Booking newBooking = new Booking(selectedCustomer, selectedVehicle, rentalDays, totalAmount);
        bookings[bookingCount++] = newBooking;

        // Step 8: Mark the vehicle unavailable
        selectedVehicle.availabilityStatus = false;

        System.out.println("\nBooking Confirmed Successfully!");
        newBooking.displayBooking();
    }

    // 2. Search for a booking by Booking ID
    public Booking findBookingById(int bookingId) {
        for (int i = 0; i < bookingCount; i++) {
            if (bookings[i] != null && bookings[i].bookingId == bookingId) {
                return bookings[i];
            }
        }
        return null;
    }

    // 3. Display all booking records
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
}
