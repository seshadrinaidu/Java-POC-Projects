package com.CarRentalII.ui;

import com.CarRentalII.exception.RentalException;
import com.CarRentalII.model.Booking;
import com.CarRentalII.model.BookingStatus;
import com.CarRentalII.model.Customer;
import com.CarRentalII.model.PaymentMethod;
import com.CarRentalII.model.PriceBreakdown;
import com.CarRentalII.model.Vehicle;
import com.CarRentalII.model.VehicleCategory;
import com.CarRentalII.service.BookingService;
import com.CarRentalII.service.CustomerService;
import com.CarRentalII.service.PricingPolicy;
import com.CarRentalII.service.RentalService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Interactive console controller coordinating user menus with domain services.
 */
public class CarRentalApp {
    private static final String VEHICLE_ROW_FMT = "%-5s %-14s %-12s %-9s %-5s %-14s %-14s %-10s%n";
    private static final String CUSTOMER_ROW_FMT = "%-6s %-22s %-12s %-18s %-4s%n";
    private static final String BOOKING_ROW_FMT = "%-6s %-18s %-24s %-12s %-12s %-14s %-10s%n";

    private final ConsoleIO io;
    private final RentalService rentalService;
    private final CustomerService customerService;
    private final BookingService bookingService;

    public CarRentalApp(ConsoleIO io,
                        RentalService rentalService,
                        CustomerService customerService,
                        BookingService bookingService) {
        this.io = io;
        this.rentalService = rentalService;
        this.customerService = customerService;
        this.bookingService = bookingService;
    }

    public void run() {
        io.printHeader("WELCOME TO CAR RENTAL SYSTEM II");
        try {
            boolean running = true;
            while (running) {
                printMainMenu();
                int choice = io.readIntInRange("Select an option (0-4): ", 0, 4);
                switch (choice) {
                    case 1 -> handleFleetMenu();
                    case 2 -> handleCustomerMenu();
                    case 3 -> handleBookingMenu();
                    case 4 -> displayReport();
                    case 0 -> running = false;
                }
            }
        } catch (ConsoleIO.EndOfInputException ignored) {
            io.printInfo("\nInput stream closed.");
        }
        io.printInfo("\nThank you for using Car Rental System II. Goodbye!");
    }

    private void printMainMenu() {
        io.printHeader("MAIN MENU");
        io.printInfo("1. Fleet & Search");
        io.printInfo("2. Customers");
        io.printInfo("3. Bookings");
        io.printInfo("4. Reports & Summary");
        io.printInfo("0. Exit");
    }

    // ==================== FLEET MENU ====================

    private void handleFleetMenu() {
        boolean inMenu = true;
        while (inMenu) {
            io.printHeader("FLEET & SEARCH");
            io.printInfo(" 1. View Available Vehicles");
            io.printInfo(" 2. View All Vehicles (Including Rented)");
            io.printInfo(" 3. Filter by Category");
            io.printInfo(" 4. Filter by Brand");
            io.printInfo(" 5. Filter by Model");
            io.printInfo(" 6. Filter by Number of Seats");
            io.printInfo(" 7. Filter by Maximum Daily Budget");
            io.printInfo(" 8. Sort Available Vehicles by Price");
            io.printInfo(" 9. Add New Vehicle");
            io.printInfo("10. Update Vehicle Daily Rate");
            io.printInfo("11. Remove Vehicle");
            io.printInfo(" 0. Back to Main Menu");

            int choice = io.readIntInRange("Select an option (0-11): ", 0, 11);
            executeSafely(() -> {
                switch (choice) {
                    case 1 -> printVehicleTable("AVAILABLE VEHICLES", rentalService.getAvailableVehicles());
                    case 2 -> printVehicleTable("ALL FLEET VEHICLES", rentalService.getAllVehicles());
                    case 3 -> filterByCategory();
                    case 4 -> {
                        String brand = io.readNonBlank("Enter Brand (partial match allowed): ");
                        printVehicleTable("VEHICLES MATCHING BRAND: " + brand, rentalService.filterByBrand(brand));
                    }
                    case 5 -> {
                        String model = io.readNonBlank("Enter Model (partial match allowed): ");
                        printVehicleTable("VEHICLES MATCHING MODEL: " + model, rentalService.filterByModel(model));
                    }
                    case 6 -> {
                        int seats = io.readPositiveInt("Enter Number of Seats: ");
                        printVehicleTable("VEHICLES WITH " + seats + " SEATS", rentalService.filterBySeats(seats));
                    }
                    case 7 -> {
                        BigDecimal budget = io.readDecimal("Enter Maximum Total Daily Budget (Rs.): ", false);
                        printVehicleTable("VEHICLES WITHIN " + ConsoleIO.formatMoney(budget) + "/DAY",
                                rentalService.filterByMaxBudget(budget));
                    }
                    case 8 -> sortVehiclesByPrice();
                    case 9 -> addVehicleFlow();
                    case 10 -> updateVehicleRateFlow();
                    case 11 -> removeVehicleFlow();
                    default -> {
                    }
                }
            });
            if (choice == 0) {
                inMenu = false;
            }
        }
    }

    private void filterByCategory() {
        io.printInfo("\n1. Regular Cars");
        io.printInfo("2. Luxury Cars");
        io.printInfo("3. Electric Cars");
        io.printInfo("0. Cancel");
        int choice = io.readIntInRange("Choose Category (0-3): ", 0, 3);
        VehicleCategory category = switch (choice) {
            case 1 -> VehicleCategory.REGULAR;
            case 2 -> VehicleCategory.LUXURY;
            case 3 -> VehicleCategory.ELECTRIC;
            default -> null;
        };
        if (category == null) {
            return;
        }
        printVehicleTable(category.getDisplayName().toUpperCase() + " CARS",
                rentalService.filterByCategory(category));
    }

    private void sortVehiclesByPrice() {
        io.printInfo("\n1. Low to High");
        io.printInfo("2. High to Low");
        int choice = io.readIntInRange("Sort order (1-2): ", 1, 2);
        boolean ascending = choice == 1;
        printVehicleTable(
                ascending ? "AVAILABLE VEHICLES (PRICE: LOW TO HIGH)" : "AVAILABLE VEHICLES (PRICE: HIGH TO LOW)",
                rentalService.getAvailableSortedByPrice(ascending));
    }

    private void addVehicleFlow() {
        io.printHeader("ADD NEW VEHICLE");
        io.printInfo("1. Regular Car");
        io.printInfo("2. Luxury Car");
        io.printInfo("3. Electric Car");
        io.printInfo("0. Cancel");
        int type = io.readIntInRange("Select Vehicle Type (0-3): ", 0, 3);
        if (type == 0) {
            return;
        }

        String brand = io.readNonBlank("Brand: ");
        String model = io.readNonBlank("Model: ");
        BigDecimal rentPerDay = io.readDecimal("Base Rent Per Day (Rs.): ", false);
        int seats = io.readIntInRange("Number of Seats (2-15): ", 2, 15);
        String transmission = io.readNonBlank("Transmission (Manual/Automatic): ");

        Vehicle created = switch (type) {
            case 1 -> {
                String fuelType = io.readNonBlank("Fuel Type (Petrol/Diesel/CNG): ");
                yield rentalService.addRegularCar(brand, model, rentPerDay, seats, fuelType, transmission);
            }
            case 2 -> {
                String fuelType = io.readNonBlank("Fuel Type (Petrol/Diesel/Hybrid): ");
                BigDecimal chauffeur = io.readDecimal("Chauffeur Charge Per Day (Rs.): ", true);
                yield rentalService.addLuxuryCar(brand, model, rentPerDay, seats, fuelType, transmission, chauffeur);
            }
            case 3 -> {
                int rangeKm = io.readPositiveInt("Battery Range (km): ");
                BigDecimal chargingFee = io.readDecimal("Charging Fee Per Day (Rs.): ", true);
                yield rentalService.addElectricCar(brand, model, rentPerDay, seats, transmission, rangeKm, chargingFee);
            }
            default -> throw new RentalException("Unsupported vehicle type.");
        };

        io.printSuccess("Vehicle added successfully with ID: " + created.getVehicleId());
        printVehicleTable("ADDED VEHICLE", List.of(created));
    }

    private void updateVehicleRateFlow() {
        int vehicleId = io.readPositiveInt("Enter Vehicle ID to update rate: ");
        Vehicle vehicle = rentalService.getByIdOrThrow(vehicleId);
        io.printInfo("Current Base Rent for " + vehicle.getFullName() + ": "
                + ConsoleIO.formatMoney(vehicle.getRentPerDay()) + "/day");
        BigDecimal newRate = io.readDecimal("Enter New Base Rent Per Day (Rs.): ", false);
        rentalService.updateDailyRate(vehicleId, newRate);
        io.printSuccess("Updated base rent for ID " + vehicleId + " to "
                + ConsoleIO.formatMoney(vehicle.getRentPerDay()) + "/day.");
    }

    private void removeVehicleFlow() {
        int vehicleId = io.readPositiveInt("Enter Vehicle ID to remove: ");
        Vehicle vehicle = rentalService.getByIdOrThrow(vehicleId);
        if (!io.readConfirmation("Remove " + vehicle.getFullName() + " (ID " + vehicleId + ")?")) {
            io.printInfo("Removal cancelled.");
            return;
        }
        rentalService.removeVehicle(vehicleId);
        io.printSuccess("Removed vehicle ID " + vehicleId + " (" + vehicle.getFullName() + ").");
    }

    private void printVehicleTable(String title, List<Vehicle> vehicles) {
        io.printHeader(title);
        if (vehicles.isEmpty()) {
            io.printInfo("No matching vehicles found.");
            return;
        }
        System.out.printf(VEHICLE_ROW_FMT,
                "ID", "Brand", "Model", "Category", "Seats", "Base/Day", "Total/Day", "Status");
        System.out.println("-".repeat(92));
        for (Vehicle v : vehicles) {
            System.out.printf(VEHICLE_ROW_FMT,
                    v.getVehicleId(),
                    truncate(v.getBrand(), 14),
                    truncate(v.getModel(), 12),
                    v.getCategory().getDisplayName(),
                    v.getSeats(),
                    ConsoleIO.formatMoney(v.getRentPerDay()),
                    ConsoleIO.formatMoney(v.getTotalDailyRate()),
                    v.isAvailable() ? "Available" : "Rented");
            System.out.println("      Specs: " + v.getSpecsSummary());
        }
        System.out.println("Total shown: " + vehicles.size());
    }

    // ==================== CUSTOMER MENU ====================

    private void handleCustomerMenu() {
        boolean inMenu = true;
        while (inMenu) {
            io.printHeader("CUSTOMERS");
            io.printInfo("1. Register Customer");
            io.printInfo("2. View All Customers");
            io.printInfo("3. Search Customer (ID or Mobile)");
            io.printInfo("4. Update Customer Details");
            io.printInfo("5. View Customer Booking History");
            io.printInfo("0. Back to Main Menu");

            int choice = io.readIntInRange("Select an option (0-5): ", 0, 5);
            executeSafely(() -> {
                switch (choice) {
                    case 1 -> registerCustomerFlow();
                    case 2 -> printCustomerTable("REGISTERED CUSTOMERS", customerService.getAllCustomers());
                    case 3 -> searchCustomerFlow();
                    case 4 -> updateCustomerFlow();
                    case 5 -> viewCustomerHistoryFlow();
                    default -> {
                    }
                }
            });
            if (choice == 0) {
                inMenu = false;
            }
        }
    }

    private void registerCustomerFlow() {
        io.printHeader("REGISTER CUSTOMER");
        String name = io.readNonBlank("Full Name: ");
        String mobile = io.readNonBlank("Mobile Number (10 digits): ");
        String license = io.readNonBlank("Driving License Number: ");
        int age = io.readIntInRange("Age (18-100): ", 18, 100);

        Customer customer = customerService.registerCustomer(name, mobile, license, age);
        io.printSuccess("Customer registered successfully with ID: " + customer.getCustomerId());
        printCustomerTable("NEW CUSTOMER", List.of(customer));
    }

    private void searchCustomerFlow() {
        io.printInfo("\n1. Search by Customer ID");
        io.printInfo("2. Search by Mobile Number");
        int mode = io.readIntInRange("Choose search mode (1-2): ", 1, 2);

        Optional<Customer> found;
        if (mode == 1) {
            int id = io.readPositiveInt("Enter Customer ID: ");
            found = customerService.findById(id);
        } else {
            String mobile = io.readNonBlank("Enter 10-digit Mobile Number: ");
            found = customerService.findByMobile(mobile);
        }

        if (found.isPresent()) {
            printCustomerTable("CUSTOMER FOUND", List.of(found.get()));
        } else {
            io.printInfo("No matching customer found.");
        }
    }

    private void updateCustomerFlow() {
        int id = io.readPositiveInt("Enter Customer ID to update: ");
        Customer existing = customerService.getByIdOrThrow(id);
        io.printInfo("Updating " + existing.getName() + " (press Enter to keep current value).");

        String name = io.readOptionalString("Name [" + existing.getName() + "]: ");
        String mobile = io.readOptionalString("Mobile [" + existing.getMobileNumber() + "]: ");
        String license = io.readOptionalString("Driving License [" + existing.getDrivingLicenseNumber() + "]: ");
        Integer age = io.readOptionalInt("Age [" + existing.getAge() + "]: ", 18, 100);

        Customer updated = customerService.updateCustomer(id, name, mobile, license, age);
        io.printSuccess("Customer ID " + id + " updated successfully.");
        printCustomerTable("UPDATED CUSTOMER", List.of(updated));
    }

    private void viewCustomerHistoryFlow() {
        int customerId = io.readPositiveInt("Enter Customer ID: ");
        Customer customer = customerService.getByIdOrThrow(customerId);
        List<Booking> history = bookingService.getBookingsByCustomer(customerId);
        printBookingTable("BOOKING HISTORY FOR " + customer.getName().toUpperCase(), history);
    }

    private void printCustomerTable(String title, List<Customer> customers) {
        io.printHeader(title);
        if (customers.isEmpty()) {
            io.printInfo("No customers registered.");
            return;
        }
        System.out.printf(CUSTOMER_ROW_FMT, "ID", "Name", "Mobile", "Driving License", "Age");
        System.out.println("-".repeat(70));
        for (Customer c : customers) {
            System.out.printf(CUSTOMER_ROW_FMT,
                    c.getCustomerId(),
                    truncate(c.getName(), 22),
                    c.getMobileNumber(),
                    c.getDrivingLicenseNumber(),
                    c.getAge());
        }
        System.out.println("Total shown: " + customers.size());
    }

    // ==================== BOOKING MENU ====================

    private void handleBookingMenu() {
        boolean inMenu = true;
        while (inMenu) {
            io.printHeader("BOOKINGS");
            io.printInfo("1. Create New Booking");
            io.printInfo("2. View All Bookings");
            io.printInfo("3. View Active Bookings");
            io.printInfo("4. Find Booking by ID");
            io.printInfo("5. Return Vehicle (Complete Booking)");
            io.printInfo("6. Cancel Booking");
            io.printInfo("0. Back to Main Menu");

            int choice = io.readIntInRange("Select an option (0-6): ", 0, 6);
            executeSafely(() -> {
                switch (choice) {
                    case 1 -> createBookingFlow();
                    case 2 -> printBookingTable("ALL BOOKINGS", bookingService.getAllBookings());
                    case 3 -> printBookingTable("ACTIVE BOOKINGS", bookingService.getActiveBookings());
                    case 4 -> findBookingFlow();
                    case 5 -> returnVehicleFlow();
                    case 6 -> cancelBookingFlow();
                    default -> {
                    }
                }
            });
            if (choice == 0) {
                inMenu = false;
            }
        }
    }

    private void createBookingFlow() {
        io.printHeader("CREATE NEW BOOKING");
        int customerId = io.readPositiveInt("Enter Customer ID: ");
        customerService.getByIdOrThrow(customerId);

        int vehicleId = io.readPositiveInt("Enter Vehicle ID: ");
        Vehicle vehicle = rentalService.getByIdOrThrow(vehicleId);
        if (!vehicle.isAvailable()) {
            throw new RentalException("Vehicle ID " + vehicleId + " is currently rented.");
        }

        LocalDate startDate = io.readDateOrDefault("Start Date", LocalDate.now());
        if (startDate.isBefore(LocalDate.now())) {
            throw new RentalException("Start date cannot be in the past.");
        }
        int rentalDays = io.readIntInRange("Rental Days (1-365): ", 1, 365);

        PriceBreakdown estimate = PricingPolicy.calculateInitialPrice(vehicle, rentalDays);
        io.printInfo("\nEstimated Total (incl. 18% GST"
                + (estimate.discount().signum() > 0 ? " & long-term discount" : "")
                + "): " + ConsoleIO.formatMoney(estimate.totalAmount()));

        PaymentMethod paymentMethod = choosePaymentMethod();
        if (paymentMethod == null) {
            io.printInfo("Booking cancelled.");
            return;
        }

        Booking booking = bookingService.createBooking(customerId, vehicleId, startDate, rentalDays, paymentMethod);
        io.printSuccess("Booking confirmed!");
        printInvoice(booking, "BOOKING RECEIPT");
    }

    private PaymentMethod choosePaymentMethod() {
        io.printInfo("\nSelect Payment Method:");
        io.printInfo("1. Cash");
        io.printInfo("2. Card");
        io.printInfo("3. UPI");
        io.printInfo("0. Cancel Booking");
        return switch (io.readIntInRange("Choice (0-3): ", 0, 3)) {
            case 1 -> PaymentMethod.CASH;
            case 2 -> PaymentMethod.CARD;
            case 3 -> PaymentMethod.UPI;
            default -> null;
        };
    }

    private void findBookingFlow() {
        int bookingId = io.readPositiveInt("Enter Booking ID: ");
        Booking booking = bookingService.getByIdOrThrow(bookingId);
        printInvoice(booking, "BOOKING DETAILS");
    }

    private void returnVehicleFlow() {
        io.printHeader("RETURN VEHICLE");
        int bookingId = io.readPositiveInt("Enter Booking ID: ");
        Booking existing = bookingService.getByIdOrThrow(bookingId);
        if (existing.getStatus() != BookingStatus.CONFIRMED) {
            throw new RentalException(
                    "Booking #" + bookingId + " is already " + existing.getStatus().getDisplayName() + ".");
        }
        io.printInfo("Expected Return Date: " + existing.getExpectedReturnDate());
        LocalDate returnDate = io.readDateOrDefault("Actual Return Date", LocalDate.now());
        Booking completed = bookingService.returnVehicle(bookingId, returnDate);

        io.printSuccess("Vehicle returned and marked available again.");
        printInvoice(completed, "FINAL INVOICE");
    }

    private void cancelBookingFlow() {
        io.printHeader("CANCEL BOOKING");
        int bookingId = io.readPositiveInt("Enter Booking ID: ");
        Booking existing = bookingService.getByIdOrThrow(bookingId);
        if (existing.getStatus() != BookingStatus.CONFIRMED) {
            throw new RentalException(
                    "Booking #" + bookingId + " is already " + existing.getStatus().getDisplayName() + ".");
        }
        LocalDate cancelDate = io.readDateOrDefault("Cancellation Date", LocalDate.now());
        BigDecimal previewFee = PricingPolicy.calculateCancellationFee(existing, cancelDate);
        io.printInfo("Cancellation Fee: " + ConsoleIO.formatMoney(previewFee));
        io.printInfo("Estimated Refund: "
                + ConsoleIO.formatMoney(existing.getPriceBreakdown().totalAmount().subtract(previewFee)));

        if (!io.readConfirmation("Confirm cancellation of Booking #" + bookingId + "?")) {
            io.printInfo("Cancellation aborted.");
            return;
        }

        Booking cancelled = bookingService.cancelBooking(bookingId, cancelDate);
        io.printSuccess("Booking #" + bookingId + " cancelled. Vehicle is now available.");
        printInvoice(cancelled, "CANCELLATION SUMMARY");
    }

    private void printBookingTable(String title, List<Booking> bookings) {
        io.printHeader(title);
        if (bookings.isEmpty()) {
            io.printInfo("No bookings found.");
            return;
        }
        System.out.printf(BOOKING_ROW_FMT,
                "ID", "Customer", "Vehicle", "Start Date", "Due Date", "Total", "Status");
        System.out.println("-".repeat(98));
        for (Booking b : bookings) {
            System.out.printf(BOOKING_ROW_FMT,
                    b.getBookingId(),
                    truncate(b.getCustomer().getName(), 18),
                    truncate(b.getVehicleDisplaySnapshot(), 24),
                    b.getStartDate(),
                    b.getExpectedReturnDate(),
                    ConsoleIO.formatMoney(b.getPriceBreakdown().totalAmount()),
                    b.getStatus().getDisplayName());
        }
        System.out.println("Total shown: " + bookings.size());
    }

    private void printInvoice(Booking booking, String title) {
        PriceBreakdown p = booking.getPriceBreakdown();
        io.printHeader(title + " (#" + booking.getBookingId() + ")");
        System.out.printf("  %-24s : %s%n", "Status", booking.getStatus().getDisplayName());
        System.out.printf("  %-24s : %s (ID: %d)%n", "Customer",
                booking.getCustomer().getName(), booking.getCustomer().getCustomerId());
        System.out.printf("  %-24s : %s (ID: %d)%n", "Vehicle",
                booking.getVehicleDisplaySnapshot(), booking.getVehicle().getVehicleId());
        System.out.printf("  %-24s : %s%n", "Start Date", booking.getStartDate());
        System.out.printf("  %-24s : %s (%d day(s))%n", "Expected Return",
                booking.getExpectedReturnDate(), booking.getRentalDays());
        if (booking.getActualReturnDate() != null) {
            System.out.printf("  %-24s : %s (Late: %d day(s))%n", "Actual Return",
                    booking.getActualReturnDate(), booking.getLateDays());
        }
        System.out.printf("  %-24s : %s%n", "Payment Method", booking.getPaymentMethod().getDisplayName());
        System.out.println("-".repeat(48));
        System.out.printf("  %-24s : %s%n", "Base Rent", ConsoleIO.formatMoney(p.baseAmount()));
        if (p.extraCharges().signum() > 0) {
            System.out.printf("  %-24s : %s%n",
                    booking.getExtraChargeLabelSnapshot(), ConsoleIO.formatMoney(p.extraCharges()));
        }
        if (p.discount().signum() > 0) {
            System.out.printf("  %-24s : -%s%n", "Long-Term Discount", ConsoleIO.formatMoney(p.discount()));
        }
        System.out.printf("  %-24s : %s%n", "GST (18%)", ConsoleIO.formatMoney(p.tax()));
        if (p.lateFee().signum() > 0) {
            System.out.printf("  %-24s : %s%n", "Late Return Fee", ConsoleIO.formatMoney(p.lateFee()));
        }
        System.out.println("-".repeat(48));
        System.out.printf("  %-24s : %s%n", "Total Amount", ConsoleIO.formatMoney(p.totalAmount()));
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            System.out.printf("  %-24s : %s%n", "Cancellation Fee", ConsoleIO.formatMoney(p.cancellationFee()));
            System.out.printf("  %-24s : %s%n", "Refund Amount", ConsoleIO.formatMoney(p.refundAmountForCancellation()));
        }
    }

    // ==================== REPORTS ====================

    private void displayReport() {
        BookingService.RentalReport report = bookingService.generateReport();
        io.printHeader("FLEET & REVENUE REPORT");
        System.out.printf("  %-28s : %d%n", "Total Vehicles", report.totalVehicles());
        System.out.printf("  %-28s : %d%n", "Available Vehicles", report.availableVehicles());
        System.out.printf("  %-28s : %d%n", "Currently Rented", report.rentedVehicles());
        System.out.printf("  %-28s : %d%n", "Registered Customers", report.totalCustomers());
        System.out.println("-".repeat(48));
        System.out.printf("  %-28s : %d%n", "Total Bookings", report.totalBookings());
        System.out.printf("  %-28s : %d%n", "Active (Confirmed)", report.confirmedBookings());
        System.out.printf("  %-28s : %d%n", "Completed", report.completedBookings());
        System.out.printf("  %-28s : %d%n", "Cancelled", report.cancelledBookings());
        System.out.println("-".repeat(48));
        System.out.printf("  %-28s : %s%n", "Active Booking Value", ConsoleIO.formatMoney(report.activeBookingValue()));
        System.out.printf("  %-28s : %s%n", "Completed Rental Revenue", ConsoleIO.formatMoney(report.completedRevenue()));
        System.out.printf("  %-28s : %s%n", "Cancellation Fee Revenue", ConsoleIO.formatMoney(report.cancellationFeeRevenue()));
        System.out.printf("  %-28s : %s%n", "Total Earned Revenue", ConsoleIO.formatMoney(report.totalEarnedRevenue()));
    }

    private void executeSafely(Runnable action) {
        try {
            action.run();
        } catch (RentalException e) {
            io.printError(e.getMessage());
        }
    }

    private static String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }
}
