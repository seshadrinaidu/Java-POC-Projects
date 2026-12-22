package com.CarRentalI;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        RentalService rentalService = new RentalService();
        CustomerService customerService = new CustomerService();
        BookingService bookingService = new BookingService(rentalService);
        int choice = 0;

        do {
            System.out.println("\n===== CAR RENTAL SYSTEM =====");
            System.out.println("1.  Display Available Vehicles");
            System.out.println("2.  Filter by Category");
            System.out.println("3.  Filter by Brand");
            System.out.println("4.  Filter by Model");
            System.out.println("5.  Filter by Seats");
            System.out.println("6.  Filter by Budget");
            System.out.println("7.  Register Customer");
            System.out.println("8.  View Registered Customers");
            System.out.println("9.  Create Booking");
            System.out.println("10. View All Bookings");
            System.out.println("11. Return Vehicle");
            System.out.println("12. Cancel Booking");
            System.out.println("13. View Total Revenue & Summary");
            System.out.println("14. Exit");
            System.out.print("Enter your choice: ");

            if (!scanner.hasNextInt()) {
                System.out.println("Invalid input! Please enter a number between 1 and 14.");
                scanner.nextLine();
                continue;
            }

            choice = scanner.nextInt();
            scanner.nextLine(); // Consume leftover newline

            switch (choice) {
                case 1:
                    rentalService.displayVehicle();
                    break;

                case 2:
                    System.out.println("\n========== FILTER BY CATEGORY ==========");
                    System.out.println("1. Regular Cars");
                    System.out.println("2. Luxury Cars");
                    System.out.println("3. Back");
                    System.out.print("Enter Choice: ");

                    if (scanner.hasNextInt()) {
                        int category = scanner.nextInt();
                        scanner.nextLine();
                        rentalService.filterByCategory(category);
                    } else {
                        System.out.println("Invalid Category Choice!");
                        scanner.nextLine();
                    }
                    break;

                case 3:
                    System.out.print("Enter Brand Name: ");
                    String brand = scanner.nextLine();
                    rentalService.filterByBrand(brand);
                    break;

                case 4:
                    System.out.print("Enter Model Name: ");
                    String model = scanner.nextLine();
                    rentalService.filterByModel(model);
                    break;

                case 5:
                    System.out.print("Enter Number of Seats: ");
                    if (scanner.hasNextInt()) {
                        int seats = scanner.nextInt();
                        scanner.nextLine();
                        rentalService.filterBySeats(seats);
                    } else {
                        System.out.println("Invalid Seat Count!");
                        scanner.nextLine();
                    }
                    break;

                case 6:
                    System.out.print("Enter Maximum Daily Budget: ");
                    if (scanner.hasNextDouble()) {
                        double budget = scanner.nextDouble();
                        scanner.nextLine();
                        rentalService.filterByBudget(budget);
                    } else {
                        System.out.println("Invalid Budget Amount!");
                        scanner.nextLine();
                    }
                    break;

                case 7:
                    customerService.registerCustomer(scanner);
                    break;

                case 8:
                    customerService.displayAllCustomers();
                    break;

                case 9:
                    bookingService.createBooking(scanner, customerService, rentalService);
                    break;

                case 10:
                    bookingService.displayAllBookings();
                    break;

                case 11:
                    bookingService.returnVehicle(scanner);
                    break;

                case 12:
                    bookingService.cancelBooking(scanner);
                    break;

                case 13:
                    bookingService.viewTotalRevenue();
                    break;

                case 14:
                    System.out.println("Thank you for using Car Rental System!");
                    break;

                default:
                    System.out.println("Invalid Choice! Please select between 1 and 14.");
            }

        } while (choice != 14);

        scanner.close();
    }
}
