package com.CarRentalII.service;

import com.CarRentalII.exception.RentalException;
import com.CarRentalII.model.Customer;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manages customer registration, uniqueness indexes, lookup, and profile updates.
 */
public final class CustomerService {
    private final Map<Integer, Customer> customers = new LinkedHashMap<>();
    private final Set<String> registeredMobiles = new HashSet<>();
    private final Set<String> registeredLicenses = new HashSet<>();
    private final AtomicInteger idSequence = new AtomicInteger(1001);

    public CustomerService() {
        seedCustomers();
    }

    private void seedCustomers() {
        registerCustomer("Rahul Sharma", "9876543210", "TS0920210045678", 28);
        registerCustomer("Priya Reddy", "9123456789", "TS0820200098765", 25);
    }

    public Customer registerCustomer(String name, String mobileNumber, String drivingLicenseNumber, int age) {
        // Construct first to normalize and validate all fields before checking indexes
        int candidateId = idSequence.get();
        Customer customer = new Customer(candidateId, name, mobileNumber, drivingLicenseNumber, age);

        if (registeredMobiles.contains(customer.getMobileNumber())) {
            throw new RentalException("Mobile number is already registered: " + customer.getMobileNumber());
        }
        if (registeredLicenses.contains(customer.getDrivingLicenseNumber())) {
            throw new RentalException("Driving license is already registered: " + customer.getDrivingLicenseNumber());
        }

        idSequence.incrementAndGet();
        customers.put(customer.getCustomerId(), customer);
        registeredMobiles.add(customer.getMobileNumber());
        registeredLicenses.add(customer.getDrivingLicenseNumber());
        return customer;
    }

    public Customer updateCustomer(int customerId,
                                   String newName,
                                   String newMobile,
                                   String newLicense,
                                   Integer newAge) {
        Customer existing = getByIdOrThrow(customerId);

        String targetName = (newName == null || newName.isBlank()) ? existing.getName() : newName;
        String targetMobile = (newMobile == null || newMobile.isBlank()) ? existing.getMobileNumber() : newMobile;
        String targetLicense = (newLicense == null || newLicense.isBlank()) ? existing.getDrivingLicenseNumber() : newLicense;
        int targetAge = newAge == null ? existing.getAge() : newAge;

        // Validate candidate values before mutating the stored record or indexes
        Customer validated = new Customer(customerId, targetName, targetMobile, targetLicense, targetAge);

        boolean mobileChanged = !validated.getMobileNumber().equals(existing.getMobileNumber());
        if (mobileChanged && registeredMobiles.contains(validated.getMobileNumber())) {
            throw new RentalException("Mobile number is already registered: " + validated.getMobileNumber());
        }

        boolean licenseChanged = !validated.getDrivingLicenseNumber().equals(existing.getDrivingLicenseNumber());
        if (licenseChanged && registeredLicenses.contains(validated.getDrivingLicenseNumber())) {
            throw new RentalException("Driving license is already registered: " + validated.getDrivingLicenseNumber());
        }

        if (mobileChanged) {
            registeredMobiles.remove(existing.getMobileNumber());
            registeredMobiles.add(validated.getMobileNumber());
        }
        if (licenseChanged) {
            registeredLicenses.remove(existing.getDrivingLicenseNumber());
            registeredLicenses.add(validated.getDrivingLicenseNumber());
        }

        existing.setName(validated.getName());
        existing.setMobileNumber(validated.getMobileNumber());
        existing.setDrivingLicenseNumber(validated.getDrivingLicenseNumber());
        existing.setAge(validated.getAge());
        return existing;
    }

    public Optional<Customer> findById(int customerId) {
        return Optional.ofNullable(customers.get(customerId));
    }

    public Customer getByIdOrThrow(int customerId) {
        Customer customer = customers.get(customerId);
        if (customer == null) {
            throw new RentalException("Customer not found with ID: " + customerId);
        }
        return customer;
    }

    public Optional<Customer> findByMobile(String mobileNumber) {
        if (mobileNumber == null || mobileNumber.isBlank()) {
            return Optional.empty();
        }
        String cleaned = mobileNumber.trim();
        return customers.values().stream()
                .filter(c -> c.getMobileNumber().equals(cleaned))
                .findFirst();
    }

    public List<Customer> getAllCustomers() {
        return List.copyOf(customers.values());
    }

    public int getTotalCount() {
        return customers.size();
    }
}
