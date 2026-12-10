package com.railwayticketreservation;

import java.util.Arrays;
import java.util.Scanner;
public class RailwayTicketReservation {
    private static final int[] tickets = new int[10];
    static {
        Arrays.fill(tickets, 1);
    }
    public static void showSeats() {
        System.out.println("\n---------- SEAT STATUS ----------");
        System.out.println("1 = Available | 0 = Booked");
        System.out.println(Arrays.toString(tickets));
        for (int i = 0; i < tickets.length; i++) {
            if (tickets[i] == 1) {
                System.out.println("Seat " + i + " : Available");
            } else {
                System.out.println("Seat " + i + " : Booked");
            }
        }
    }
    public static int countAvailableSeats() {
        int availableCount = 0;
        for (int i = 0; i < tickets.length; i++) {
            if (tickets[i] == 1) {
                availableCount++;
            }
        }
        return availableCount;
    }
    public static void showAvailableTickets() {
        int availableCount = countAvailableSeats();
        int bookedCount = tickets.length - availableCount;
        System.out.println("\n-------- RESERVATION SUMMARY --------");
        System.out.println("Total Seats     : " + tickets.length);
        System.out.println("Available Seats : " + availableCount);
        System.out.println("Booked Seats    : " + bookedCount);
        System.out.print("Available Seat Numbers : ");
        for (int i = 0; i < tickets.length; i++) {
            if (tickets[i] == 1) {
                System.out.print(i + " | ");
            }
        }
        System.out.println();
        System.out.print("Booked Seat Numbers    : ");
        for (int i = 0; i < tickets.length; i++) {
            if (tickets[i] == 0) {
                System.out.print(i + " | ");
            }
        }
        System.out.println();
    }
    public static void bookTicket(Scanner scanner) {

        if (countAvailableSeats() == 0) {
            System.out.println("Sorry! All Seats Are Booked.");
            return;
        }
        while (true) {
            System.out.print("Choose Your Seat (0-9) or -1 to Go Back: ");
            if (!scanner.hasNextInt()) {
                System.out.println("Invalid Input! Enter a number.");
                scanner.next();
                continue;
            }
            int bookSeat = scanner.nextInt();

            if (bookSeat == -1) {
                return;
            }
            if (bookSeat < 0 || bookSeat >= tickets.length) {
                System.out.println("Invalid Seat Number!");
                continue;
            }
            if (tickets[bookSeat] == 1) {
                tickets[bookSeat] = 0;
                System.out.println("Ticket Booked Successfully!");
                System.out.println("Your Seat Number: " + bookSeat);
                showSeats();
                return;
            } else {
                System.out.println("Seat Already Booked!");
                System.out.println("Please Choose Another Seat.");
            }
        }
    }
    public static void cancelTicket(Scanner scanner) {
        if (countAvailableSeats() == tickets.length) {
            System.out.println("No Booked Tickets Available to Cancel.");
            return;
        }
        while (true) {
            System.out.print("Enter Seat Number (0-9) or -1 to Go Back: ");
            if (!scanner.hasNextInt()) {
                System.out.println("Invalid Input! Enter a number.");
                scanner.next();
                continue;
            }
            int seatNumber = scanner.nextInt();
            if (seatNumber == -1) {
                return;
            }
            if (seatNumber < 0 || seatNumber >= tickets.length) {
                System.out.println("Invalid Seat Number!");
                continue;
            }
            if (tickets[seatNumber] == 0) {
                tickets[seatNumber] = 1;
                System.out.println("Ticket Cancelled Successfully!");
                System.out.println("Cancelled Seat Number: " + seatNumber);
                showSeats();
                return;
            } else {
                System.out.println("Seat Is Already Available!");
                System.out.println("Only Booked Tickets Can Be Cancelled.");
            }
        }
    }
}