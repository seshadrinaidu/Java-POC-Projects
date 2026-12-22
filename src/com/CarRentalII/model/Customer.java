package com.CarRentalII.model;

import com.CarRentalII.exception.RentalException;

import java.util.Objects;

/**
 * Registered rental customer with validated contact and license details.
 */
public class Customer {
    private final int customerId;
    private String name;
    private String mobileNumber;
    private String drivingLicenseNumber;
    private int age;

    public Customer(int customerId, String name, String mobileNumber, String drivingLicenseNumber, int age) {
        if (customerId <= 0) {
            throw new RentalException("Customer ID must be positive.");
        }
        this.customerId = customerId;
        this.name = validateName(name);
        this.mobileNumber = validateMobile(mobileNumber);
        this.drivingLicenseNumber = validateLicense(drivingLicenseNumber);
        this.age = validateAge(age);
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = validateName(name);
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = validateMobile(mobileNumber);
    }

    public String getDrivingLicenseNumber() {
        return drivingLicenseNumber;
    }

    public void setDrivingLicenseNumber(String drivingLicenseNumber) {
        this.drivingLicenseNumber = validateLicense(drivingLicenseNumber);
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = validateAge(age);
    }

    private static String validateName(String name) {
        String cleaned = name == null ? "" : name.trim();
        if (cleaned.length() < 2 || !cleaned.matches("[A-Za-z][A-Za-z .'-]*")) {
            throw new RentalException("Customer name must be at least 2 characters and contain valid letters.");
        }
        return cleaned;
    }

    private static String validateMobile(String mobileNumber) {
        String cleaned = mobileNumber == null ? "" : mobileNumber.trim();
        if (!cleaned.matches("\\d{10}")) {
            throw new RentalException("Mobile number must contain exactly 10 digits.");
        }
        return cleaned;
    }

    private static String validateLicense(String drivingLicenseNumber) {
        String cleaned = drivingLicenseNumber == null ? "" : drivingLicenseNumber.trim().toUpperCase();
        if (!cleaned.matches("[A-Z0-9-]{5,20}")) {
            throw new RentalException("Driving license must be 5-20 alphanumeric characters (hyphens allowed).");
        }
        return cleaned;
    }

    private static int validateAge(int age) {
        if (age < 18 || age > 100) {
            throw new RentalException("Customer age must be between 18 and 100.");
        }
        return age;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer other)) return false;
        return customerId == other.customerId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(customerId);
    }
}
