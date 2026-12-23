package com.carParkingSlotBooking;

import java.util.Scanner;

public class Slots {
    // int[] defaults to 0 automatically (0 = Available, 1 = Booked)
    static int[] slots = new int[10];

    public static void showSlots() {
        System.out.println("\n--- SLOT STATUS ---");
        for (int i = 0; i < slots.length; i++) {
            String status = (slots[i] == 0) ? "Available" : "Booked";
            System.out.println("Slot " + i + " : " + status);
        }
    }

    public static int countAvailableSlots() {
        int availableSlots = 0;
        for (int slot : slots) {
            if (slot == 0) {
                availableSlots++;
            }
        }
        return availableSlots;
    }

    public static void availableSlots() {
        int availableCount = countAvailableSlots();
        int bookedCount = slots.length - availableCount;

        System.out.println("\n-------- RESERVATION SUMMARY --------");
        System.out.println("Total slots     : " + slots.length);
        System.out.println("Available slots : " + availableCount);
        System.out.println("Booked slots    : " + bookedCount);

        System.out.print("Available Slot Numbers : ");
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] == 0) {
                System.out.print(i + " | ");
            }
        }
        System.out.println();

        System.out.print("Booked Slot Numbers    : ");
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] == 1) {
                System.out.print(i + " | ");
            }
        }
        System.out.println();
    }

    public static void bookSlot(Scanner scanner) {
        if (countAvailableSlots() == 0) {
            System.out.println("All slots are currently booked!");
            return;
        }

        while (true) {
            System.out.print("Choose Your Slot (0-9) or -1 to exit: ");
            if (!scanner.hasNextInt()) {
                System.out.println("Invalid input! Please enter a number.");
                scanner.next();
                continue;
            }

            int slotNumber = scanner.nextInt();
            if (slotNumber == -1) {
                return;
            }

            if (slotNumber < 0 || slotNumber >= slots.length) {
                System.out.println("Invalid Slot! Choose between 0 and " + (slots.length - 1) + ".");
                continue;
            }

            if (slots[slotNumber] == 0) {
                slots[slotNumber] = 1;
                System.out.println("Slot " + slotNumber + " booked successfully!");
                showSlots();
                return;
            } else {
                System.out.println("Slot " + slotNumber + " is already booked. Please choose another slot.");
            }
        }
    }

    public static void cancelSlot(Scanner scanner) {
        if (countAvailableSlots() == slots.length) {
            System.out.println("No booked slots available to cancel.");
            return;
        }

        while (true) {
            System.out.print("Choose Slot to Cancel (0-9) or -1 to exit: ");
            if (!scanner.hasNextInt()) {
                System.out.println("Invalid input! Please enter a number.");
                scanner.next();
                continue;
            }

            int slotNumber = scanner.nextInt();
            if (slotNumber == -1) {
                return;
            }

            if (slotNumber < 0 || slotNumber >= slots.length) {
                System.out.println("Invalid Slot! Choose between 0 and " + (slots.length - 1) + ".");
                continue; // Fixed: prevents ArrayIndexOutOfBoundsException
            }

            if (slots[slotNumber] == 1) {
                slots[slotNumber] = 0;
                System.out.println("Booking for Slot " + slotNumber + " has been cancelled.");
                showSlots();
                return;
            } else {
                System.out.println("Slot " + slotNumber + " is not booked. Only booked slots can be cancelled.");
            }
        }
    }
}
