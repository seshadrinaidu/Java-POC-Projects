package com.CarRental;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        LuxuryCar car1 = new LuxuryCar("Mercedes-Benz", "S-Class", 25000.0, 5, 3000);
        Scanner scanner=new Scanner(System.in);
        System.out.print("Enter total Days: ");
        int totalDays= scanner.nextInt();
        double totalRent=  car1.totalRent(totalDays);
        car1.showDetails();
        System.out.println("Total Rent: "+totalRent);
    }
}
