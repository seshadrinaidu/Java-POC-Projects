package com.CarRentalII.service;

import com.CarRentalII.exception.RentalException;
import com.CarRentalII.model.Car;
import com.CarRentalII.model.ElectricCar;
import com.CarRentalII.model.LuxuryCar;
import com.CarRentalII.model.Vehicle;
import com.CarRentalII.model.VehicleCategory;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manages the vehicle fleet, O(1) lookups by ID, filtering, and sorting.
 */
public final class RentalService {
    private final Map<Integer, Vehicle> vehicles = new LinkedHashMap<>();
    private final AtomicInteger idSequence = new AtomicInteger(101);

    public RentalService() {
        seedFleet();
    }

    private void seedFleet() {
        addRegularCar("Maruti Suzuki", "Swift", bd(2000), 5, "Petrol", "Manual");
        addRegularCar("Hyundai", "i20", bd(2500), 5, "Petrol", "Manual");
        addRegularCar("Honda", "City", bd(3500), 5, "Petrol", "Automatic");
        addRegularCar("Toyota", "Innova", bd(5000), 7, "Diesel", "Automatic");
        addLuxuryCar("BMW", "5 Series", bd(15000), 5, "Petrol", "Automatic", bd(3000));
        addLuxuryCar("Mercedes-Benz", "S-Class", bd(25000), 5, "Petrol", "Automatic", bd(5000));
        addElectricCar("Tata", "Nexon EV", bd(3200), 5, "Automatic", 453, bd(300));
        addElectricCar("Hyundai", "Ioniq 5", bd(7500), 5, "Automatic", 631, bd(500));
    }

    public Car addRegularCar(String brand, String model, BigDecimal rentPerDay,
                             int seats, String fuelType, String transmission) {
        int id = idSequence.getAndIncrement();
        Car car = new Car(id, brand, model, rentPerDay, true, seats, fuelType, transmission);
        vehicles.put(id, car);
        return car;
    }

    public LuxuryCar addLuxuryCar(String brand, String model, BigDecimal rentPerDay,
                                  int seats, String fuelType, String transmission,
                                  BigDecimal chauffeurChargePerDay) {
        int id = idSequence.getAndIncrement();
        LuxuryCar luxuryCar = new LuxuryCar(
                id, brand, model, rentPerDay, true, seats, fuelType, transmission, chauffeurChargePerDay);
        vehicles.put(id, luxuryCar);
        return luxuryCar;
    }

    public ElectricCar addElectricCar(String brand, String model, BigDecimal rentPerDay,
                                      int seats, String transmission, int rangeKm,
                                      BigDecimal chargingFeePerDay) {
        int id = idSequence.getAndIncrement();
        ElectricCar electricCar = new ElectricCar(
                id, brand, model, rentPerDay, true, seats, transmission, rangeKm, chargingFeePerDay);
        vehicles.put(id, electricCar);
        return electricCar;
    }

    public Optional<Vehicle> findById(int vehicleId) {
        return Optional.ofNullable(vehicles.get(vehicleId));
    }

    public Vehicle getByIdOrThrow(int vehicleId) {
        Vehicle vehicle = vehicles.get(vehicleId);
        if (vehicle == null) {
            throw new RentalException("Vehicle not found with ID: " + vehicleId);
        }
        return vehicle;
    }

    public void updateDailyRate(int vehicleId, BigDecimal newRate) {
        Vehicle vehicle = getByIdOrThrow(vehicleId);
        vehicle.setRentPerDay(newRate);
    }

    public Vehicle removeVehicle(int vehicleId) {
        Vehicle vehicle = getByIdOrThrow(vehicleId);
        if (!vehicle.isAvailable()) {
            throw new RentalException(
                    "Cannot remove vehicle ID " + vehicleId + " while it is currently rented.");
        }
        vehicles.remove(vehicleId);
        return vehicle;
    }

    public List<Vehicle> getAllVehicles() {
        return List.copyOf(vehicles.values());
    }

    public List<Vehicle> getAvailableVehicles() {
        return vehicles.values().stream()
                .filter(Vehicle::isAvailable)
                .toList();
    }

    public List<Vehicle> filterByCategory(VehicleCategory category) {
        if (category == null) {
            throw new RentalException("Invalid vehicle category.");
        }
        return vehicles.values().stream()
                .filter(Vehicle::isAvailable)
                .filter(v -> v.getCategory() == category)
                .toList();
    }

    public List<Vehicle> filterByBrand(String brandQuery) {
        String query = normalizeQuery(brandQuery, "Brand");
        return vehicles.values().stream()
                .filter(Vehicle::isAvailable)
                .filter(v -> v.getBrand().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    public List<Vehicle> filterByModel(String modelQuery) {
        String query = normalizeQuery(modelQuery, "Model");
        return vehicles.values().stream()
                .filter(Vehicle::isAvailable)
                .filter(v -> v.getModel().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    public List<Vehicle> filterBySeats(int seats) {
        if (seats <= 0) {
            throw new RentalException("Seat count must be greater than zero.");
        }
        return vehicles.values().stream()
                .filter(Vehicle::isAvailable)
                .filter(v -> v.getSeats() == seats)
                .toList();
    }

    public List<Vehicle> filterByMaxBudget(BigDecimal maxDailyBudget) {
        if (maxDailyBudget == null || maxDailyBudget.signum() <= 0) {
            throw new RentalException("Budget must be greater than zero.");
        }
        return vehicles.values().stream()
                .filter(Vehicle::isAvailable)
                .filter(v -> v.getTotalDailyRate().compareTo(maxDailyBudget) <= 0)
                .sorted(Comparator.comparing(Vehicle::getTotalDailyRate))
                .toList();
    }

    public List<Vehicle> getAvailableSortedByPrice(boolean ascending) {
        Comparator<Vehicle> comparator = Comparator.comparing(Vehicle::getTotalDailyRate);
        if (!ascending) {
            comparator = comparator.reversed();
        }
        return vehicles.values().stream()
                .filter(Vehicle::isAvailable)
                .sorted(comparator.thenComparingInt(Vehicle::getVehicleId))
                .toList();
    }

    public int getTotalCount() {
        return vehicles.size();
    }

    public long getAvailableCount() {
        return vehicles.values().stream().filter(Vehicle::isAvailable).count();
    }

    private static String normalizeQuery(String query, String label) {
        if (query == null || query.trim().isEmpty()) {
            throw new RentalException(label + " search text cannot be empty.");
        }
        return query.trim().toLowerCase(Locale.ROOT);
    }

    private static BigDecimal bd(double amount) {
        return BigDecimal.valueOf(amount);
    }
}
