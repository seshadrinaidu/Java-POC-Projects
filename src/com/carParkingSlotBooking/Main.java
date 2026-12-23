package com.carParkingSlotBooking;

import java.util.Scanner;

public class Main {
    public static void main(String[] args){
        Scanner scanner=new Scanner(System.in);
        int choice;
        System.out.println("==========================================");
        System.out.println("      PARKING SLOT BOOKING SYSTEM       ");
        System.out.println("==========================================");

        do {
            System.out.println("\n----------- Our Services -----------");
            System.out.println("1. Show All Slots");
            System.out.println("2. Book Slot");
            System.out.println("3. Available and Booked Slots");
            System.out.println("4. Cancel Slot");
            System.out.println("5. Exit");
            System.out.println("---------------------------------");
            System.out.print("Choose Your Option: ");
            if (!scanner.hasNextInt()){
                System.out.println("Invalid Input! Enter a number.");
                scanner.next();
                choice = 0;
                continue;
            }

            choice= scanner.nextByte();
            switch (choice){
                case 1:
                    Slots.showSlots();
                    break;
                case 2:
                    Slots.bookSlot(scanner);
                    break;
                case 3:
                    Slots.availableSlots();
                    break;
                case 4:
                    Slots.cancelSlot(scanner);
                    break;
                case 5:
                    break;
                default:
                    System.out.println("Invalid choice");
            }

        }while (choice!=5);
    }
}
