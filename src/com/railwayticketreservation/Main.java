package com.railwayticketreservation;

import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int choice;
        System.out.println("==========================================");
        System.out.println("      RAILWAY TICKET BOOKING SYSTEM       ");
        System.out.println("==========================================");
        do {
            System.out.println("\n----------- Our Services -----------");
            System.out.println("1. Show All Seats");
            System.out.println("2. Book Ticket");
            System.out.println("3. Available and Booked Tickets");
            System.out.println("4. Cancel Ticket");
            System.out.println("5. Exit");
            System.out.println("---------------------------------");
            System.out.print("Choose Your Option: ");
            if (!scanner.hasNextInt()) {
                System.out.println("Invalid Input! Enter a number.");
                scanner.next();
                choice = 0;
                continue;
            }
            choice = scanner.nextInt();
            switch (choice) {
                case 1:
                    RailwayTicketReservation.showSeats();
                    break;
                case 2:
                    RailwayTicketReservation.bookTicket(scanner);
                    break;
                case 3:
                    RailwayTicketReservation.showAvailableTickets();
                    break;
                case 4:
                    RailwayTicketReservation.cancelTicket(scanner);
                    break;
                case 5:
                    System.out.println("Thank you for using our services!");
                    System.out.println("Have a Safe Journey!");
                    break;
                default:
                    System.out.println("Invalid Option! Try Again.");
            }

        } while (choice != 5);
    }
}