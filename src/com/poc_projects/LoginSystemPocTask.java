package com.poc_projects;
import java.util.Scanner;
public class LoginSystemPocTask {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // Predefined credentials for demonstration
        String userName = "Naidu";
        String password = "12345";

        // Maximum login attempts
        int attempts = 3;

        System.out.println("==================================");
        System.out.println("       LOGIN ATTEMPT SYSTEM       ");
        System.out.println("==================================");

        // Authentication loop
        while (attempts > 0) {

            System.out.print("Enter Username: ");
            String enteredUsername = sc.nextLine();

            System.out.print("Enter Password: ");
            String enteredPassword = sc.nextLine();

            // Verify user credentials
            if (enteredUsername.equals(userName)
                    && enteredPassword.equals(password)) {

                System.out.println("Login Successful!");
                System.out.println("Welcome, " + userName + "!");
                break;

            } else {

                attempts--;

                System.out.println("Invalid Credentials!");
                System.out.println("Remaining Attempts: " + attempts);
                System.out.println("----------------------------------");
            }
        }

        // Lock account after exhausting all attempts
        if (attempts == 0) {
            System.out.println("Maximum login attempts exceeded!");
            System.out.println("Account Locked!");
        }

        sc.close();
    }
}