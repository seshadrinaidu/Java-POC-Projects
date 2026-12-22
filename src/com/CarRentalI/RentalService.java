package com.CarRentalI;

public class RentalService {

    // Regular Cars: Car(id, brand, model, rentPerDay, isAvailable, seats)
    Car c11 = new Car(101, "Maruti Suzuki", "Swift", 2000, true, 5);
    Car c12 = new Car(102, "Hyundai", "i20", 2500, true, 5);
    Car c13 = new Car(103, "Honda", "City", 3500, true, 5);
    Car c14 = new Car(104, "Toyota", "Innova", 5000, true, 7);

    // Luxury Cars: LuxuryCar(id, brand, model, rentPerDay, isAvailable, seats, chauffeurCharges)
    LuxuryCar l1 = new LuxuryCar(105, "BMW", "5 Series", 15000, true, 5, 3000);
    LuxuryCar l2 = new LuxuryCar(106, "Mercedes-Benz", "S-Class", 25000, true, 5, 5000);

    Vehicle[] vehicles = {c11, c12, c13, c14, l1, l2};

    public void displayVehicle() {
        boolean isFound = false;

        for (Vehicle v : vehicles) {
            if (v.availabilityStatus) {
                printVehicleDetails(v);
                isFound = true;
            }
        }

        if (!isFound) {
            System.out.println("No Vehicles Available");
        }
    }

    public void filterByCategory(int choice) {
        boolean isFound = false;

        switch (choice) {
            case 1:
                for (Vehicle v : vehicles) {
                    if (v instanceof Car && !(v instanceof LuxuryCar) && v.availabilityStatus) {
                        printVehicleDetails(v);
                        isFound = true;
                    }
                }
                if (!isFound) {
                    System.out.println("No Regular Cars Available");
                }
                break;

            case 2:
                for (Vehicle v : vehicles) {
                    if (v instanceof LuxuryCar && v.availabilityStatus) {
                        printVehicleDetails(v);
                        isFound = true;
                    }
                }
                if (!isFound) {
                    System.out.println("No Luxury Cars Available");
                }
                break;

            case 3:
                break;

            default:
                System.out.println("Invalid Choice");
        }
    }

    public void filterByBrand(String brand) {
        if (brand == null || brand.trim().isEmpty()) {
            System.out.println("Invalid Brand");
            return;
        }

        boolean isFound = false;
        String targetBrand = brand.trim();

        for (Vehicle v : vehicles) {
            if (v.availabilityStatus && v.brand.equalsIgnoreCase(targetBrand)) {
                printVehicleDetails(v);
                isFound = true;
            }
        }

        if (!isFound) {
            System.out.println("No Vehicle Found for Brand: " + targetBrand);
        }
    }

    public void filterByModel(String model) {
        if (model == null || model.trim().isEmpty()) {
            System.out.println("Invalid Model");
            return;
        }

        boolean isFound = false;
        String targetModel = model.trim();

        for (Vehicle v : vehicles) {
            if (v.availabilityStatus && v.model.equalsIgnoreCase(targetModel)) {
                printVehicleDetails(v);
                isFound = true;
            }
        }

        if (!isFound) {
            System.out.println("No Vehicle Found for Model: " + targetModel);
        }
    }

    public void filterBySeats(int seats) {
        if (seats <= 0) {
            System.out.println("Invalid Seat Count");
            return;
        }

        boolean isFound = false;

        for (Vehicle v : vehicles) {
            if (v instanceof Car && v.availabilityStatus && ((Car) v).numberOfSeats == seats) {
                printVehicleDetails(v);
                isFound = true;
            }
        }

        if (!isFound) {
            System.out.println("No Vehicle Found with " + seats + " Seats");
        }
    }

    public void filterByBudget(double budget) {
        if (budget <= 0) {
            System.out.println("Invalid Budget");
            return;
        }

        boolean isFound = false;

        for (Vehicle v : vehicles) {
            if (v.availabilityStatus) {
                double totalDailyCost = v.rentPerDay;
                if (v instanceof LuxuryCar) {
                    totalDailyCost += ((LuxuryCar) v).chauffeurCharges;
                }

                if (totalDailyCost <= budget) {
                    printVehicleDetails(v);
                    isFound = true;
                }
            }
        }

        if (!isFound) {
            System.out.println("No Budget Vehicles Found");
        }
    }

    public Vehicle findVehicleById(int vehicleId) {
        for (Vehicle v : vehicles) {
            if (v != null && v.vehicleId == vehicleId) {
                return v;
            }
        }
        return null;
    }

    public int countAvailableVehicles() {
        int count = 0;
        for (Vehicle v : vehicles) {
            if (v != null && v.availabilityStatus) {
                count++;
            }
        }
        return count;
    }

    private void printVehicleDetails(Vehicle v) {
        System.out.println("Vehicle ID: " + v.vehicleId);
        System.out.println("Brand: " + v.brand);
        System.out.println("Model: " + v.model);
        System.out.println("Rent Per Day: Rs. " + v.rentPerDay);

        if (v instanceof Car) {
            System.out.println("Seats: " + ((Car) v).numberOfSeats);
        }

        if (v instanceof LuxuryCar) {
            LuxuryCar luxuryCar = (LuxuryCar) v;
            System.out.println("Category: Luxury");
            System.out.println("Chauffeur Charges: Rs. " + luxuryCar.chauffeurCharges);
            System.out.println("Total Daily Cost: Rs. " + v.getDailyRate());
        } else {
            System.out.println("Category: Regular");
        }
        System.out.println("Refundable Security Deposit: Rs. " + v.getSecurityDeposit());

        System.out.println("----------------------------------");
    }
}
