package com.CarRentalI;

public class Customer {
    private static int idCounter = 1001;

    int customerId;
     String customerName;
    String mobileNumber;
   String drivingLicenseNumber;
     int age;

    public Customer(String customerName, String mobileNumber, String drivingLicenseNumber, int age) {
        this.customerId = idCounter++;
        this.customerName = customerName;
        this.mobileNumber = mobileNumber;
        this.drivingLicenseNumber = drivingLicenseNumber;
        this.age = age;
    }

    public void displayCustomer() {
        System.out.println("Customer ID: " + customerId);
        System.out.println("Name: " + customerName);
        System.out.println("Mobile Number: " + mobileNumber);
        System.out.println("Driving License: " + drivingLicenseNumber);
        System.out.println("Age: " + age);
        System.out.println("----------------------------------");
    }


}
