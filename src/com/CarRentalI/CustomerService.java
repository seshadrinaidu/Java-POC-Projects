package com.CarRentalI;

import java.util.Scanner;

public class CustomerService {

    Customer[] customers = new Customer[50];
    int customerCount = 0;
    public CustomerService() {
        customers[customerCount++] = new Customer("Rahul Sharma", "9876543210", "TS0920210045678", 28);
        customers[customerCount++] = new Customer("Priya Reddy", "9123456789", "TS0820200098765", 25);
    }
    public boolean isMobileExist(String mobile) {
        for (int i = 0; i < customerCount; i++) {
            if (customers[i] != null && customers[i].mobileNumber.equals(mobile)) {
                return true;
            }
        }
        return false;
    }

    public void registerCustomer(Scanner scanner) {
        System.out.println("\n===== CUSTOMER REGISTRATION =====");

        if (customerCount >= customers.length) {
            System.out.println("Customer storage is full!");
            return;
        }

        String customerName;
        while (true) {
            System.out.print("Enter Customer Name: ");
            customerName = scanner.nextLine().trim();
            if (!customerName.isEmpty()) {
                break;
            }
            System.out.println("Invalid Name! Customer name cannot be empty.");
        }
        String mobileNumber;
        while (true) {
            System.out.print("Enter Mobile Number (10 digits): ");
            mobileNumber = scanner.nextLine().trim();
            if (!mobileNumber.matches("\\d{10}")) {
                System.out.println("Invalid Mobile Number! Must contain exactly 10 digits.");
            } else if (isMobileExist(mobileNumber)) {
                System.out.println("Mobile Number already registered! Please enter a different number.");
            } else {
                break;
            }
        }
        String drivingLicenseNumber;
        while (true) {
            System.out.print("Enter Driving License Number: ");
            drivingLicenseNumber = scanner.nextLine().trim();
            if (!drivingLicenseNumber.isEmpty()) {
                break;
            }
            System.out.println("Invalid Driving License! License number cannot be empty.");
        }
        int age;
        while (true) {
            System.out.print("Enter Age: ");
            if (scanner.hasNextInt()) {
                age = scanner.nextInt();
                scanner.nextLine(); // Clear buffer
                if (age >= 18) {
                    break;
                }
                System.out.println("Invalid Age! Customer must be 18 or above.");
            } else {
                System.out.println("Invalid Input! Please enter a valid number for age.");
                scanner.next();
            }
        }
        Customer newCustomer = new Customer(customerName, mobileNumber, drivingLicenseNumber, age);
        customers[customerCount++] = newCustomer;

        System.out.println("\nCustomer Registered Successfully!");
        newCustomer.displayCustomer();
    }
    public void displayAllCustomers() {
        if (customerCount == 0) {
            System.out.println("No Customers Registered.");
            return;
        }

        System.out.println("\n===== REGISTERED CUSTOMERS =====");
        for (int i = 0; i < customerCount; i++) {
            customers[i].displayCustomer();
        }
    }
    public Customer findCustomerById(int customerId) {
        for (int i = 0; i < customerCount; i++) {
            if (customers[i].customerId == customerId) {
                return customers[i];
            }
        }
        return null;
    }
}
