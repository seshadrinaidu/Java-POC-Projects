package com.CarRentalI;

public class Booking {
    private static int idCounter = 5001;

    int bookingId;
    Customer customer;
    Vehicle vehicle;
    int rentalDays;
    double totalAmount;
    String bookingStatus = "Confirmed";

    public Booking(Customer customer, Vehicle vehicle, int rentalDays, double totalAmount) {
        this.bookingId = idCounter++;
        this.customer = customer;
        this.vehicle = vehicle;
        this.rentalDays = rentalDays;
        this.totalAmount = totalAmount;
    }

    public void displayBooking() {
        System.out.println("Booking ID: " + bookingId);
        System.out.println("Customer ID: " + customer.customerId);
        System.out.println("Customer Name: " + customer.customerName);
        System.out.println("Vehicle ID: " + vehicle.vehicleId);
        System.out.println("Vehicle Brand: " + vehicle.brand);
        System.out.println("Vehicle Model: " + vehicle.model);
        System.out.println("Rental Days: " + rentalDays);
        System.out.println("Total Amount: " + totalAmount);
        System.out.println("Booking Status: " + bookingStatus);
        System.out.println("----------------------------------");
    }
}
