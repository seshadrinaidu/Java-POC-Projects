package com.poc_projects;

import java.util.Scanner;
public class ATMSimulationSystem {
    static double accountBalance=500;
    static String atmPIN="2233";
    static double checkBalance(){
        return accountBalance;
    }
    static double depositAmount(double depositAmount){
        if (depositAmount<500){
            System.out.println("Deposit Amount must be grater than 500");
            return accountBalance;
        }
        return accountBalance=accountBalance+depositAmount;
    }
    static double withdrawMoney(double withdrawAmount){
        if(withdrawAmount<=0 || withdrawAmount>accountBalance){
            System.out.println("Invalid Withdraw Amount");
            return accountBalance;
        }
        return accountBalance=accountBalance - withdrawAmount;
    }
    public static boolean isValidPin(String pin) {
        if (pin == null) {
            return false;
        }
        return atmPIN.equals(pin);
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);

        int atmPINLoginAttempts=3;
        while (atmPINLoginAttempts>0) {
            System.out.print("Enter Your ATM Pin: ");
            String pin=sc.nextLine();
            if (isValidPin(pin)) {
                boolean isSessionActive = true;
                while (isSessionActive) {
                    System.out.println("-------ABCD Bank------");
                    System.out.println("1.Deposite Money");
                    System.out.println("2.Withdraw Money");
                    System.out.println("3.Check Balance");
                    System.out.println("4.Create Account");
                    System.out.println("5.Finish Transaction");
                    System.out.print("Choose Your Transaction: ");
                    int transaction = sc.nextInt();
                    switch (transaction) {
                        case 1:
                            System.out.print("Enter Amount to Deposit: ");
                            double dAmount = sc.nextDouble();
                            depositAmount(dAmount);
                            System.out.println("Account Balance : "+checkBalance());
                            break;
                        case 2:
                            System.out.print("Enter Amount to Withdraw: ");
                            double wAmount = sc.nextDouble();
                            withdrawMoney(wAmount);
                            System.out.println("Account Balance : "+checkBalance());
                            break;
                        case 3:
                            System.out.println("Account Balance : "+checkBalance());
                            break;
                        case 4:
                            System.out.println("To create account Please bring Valid Documents");
                            break;
                        case 5:
                            System.out.println("Thank you for banking with ABCD Bank!");
                            return;
                        default:
                            System.out.println("Choosen Transaction is Invalid");
                    }
                }
                break;
            } else {
               atmPINLoginAttempts--;
                System.out.println("Invalid Credentials!");
                System.out.println("Remaining Attempts: " + atmPINLoginAttempts);
            }
        }
        if (atmPINLoginAttempts==0){
            System.out.println("You Entered Wrong ATM PIN too many time ");
            System.out.println("Your ATM Hasbeen Blocked");
        }

    }

}
