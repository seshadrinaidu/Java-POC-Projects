package com.CarRentalII;

import com.CarRentalII.service.BookingService;
import com.CarRentalII.service.CustomerService;
import com.CarRentalII.service.RentalService;
import com.CarRentalII.ui.CarRentalApp;
import com.CarRentalII.ui.ConsoleIO;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            RentalService rentalService = new RentalService();
            CustomerService customerService = new CustomerService();
            BookingService bookingService = new BookingService(customerService, rentalService);
            ConsoleIO consoleIO = new ConsoleIO(scanner);

            new CarRentalApp(consoleIO, rentalService, customerService, bookingService).run();
        }
    }
}
