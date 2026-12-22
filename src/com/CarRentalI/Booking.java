package com.CarRentalI;

public class Booking {
    public static final double GST_RATE = 0.18;
    public static final double LATE_PENALTY_RATE = 0.20;
    public static final double CANCELLATION_FEE_RATE = 0.10;

    private static int idCounter = 5001;

    int bookingId;
    Customer customer;
    Vehicle vehicle;
    int rentalDays;
    int actualReturnDays;

    double baseRent;
    double chauffeurChargesTotal;
    double subTotal;
    double gstAmount;
    double totalAmount;

    double securityDeposit;
    double lateFee;
    double cancellationFee;
    double refundAmount;
    double additionalAmountDue;
    double finalPayableAmount;

    String bookingStatus = "Confirmed";

    public Booking(Customer customer, Vehicle vehicle, int rentalDays) {
        this.bookingId = idCounter++;
        this.customer = customer;
        this.vehicle = vehicle;
        this.rentalDays = rentalDays;

        this.baseRent = round2(vehicle.rentPerDay * rentalDays);
        if (vehicle instanceof LuxuryCar) {
            this.chauffeurChargesTotal = round2(((LuxuryCar) vehicle).chauffeurCharges * rentalDays);
        }
        this.subTotal = round2(vehicle.calculateRent(rentalDays));
        this.gstAmount = round2(this.subTotal * GST_RATE);
        this.totalAmount = round2(this.subTotal + this.gstAmount);
        this.securityDeposit = round2(vehicle.getSecurityDeposit());
        this.finalPayableAmount = this.totalAmount;
    }

    public void completeReturn(int actualReturnDays) {
        this.actualReturnDays = actualReturnDays;
        if (actualReturnDays > rentalDays) {
            int lateDays = actualReturnDays - rentalDays;
            double extraDaysCharge = lateDays * vehicle.getDailyRate();
            double penalty = extraDaysCharge * LATE_PENALTY_RATE;
            this.lateFee = round2(extraDaysCharge + penalty);
        } else {
            this.lateFee = 0.0;
        }

        double depositBalance = round2(securityDeposit - lateFee);
        if (depositBalance >= 0) {
            this.refundAmount = depositBalance;
            this.additionalAmountDue = 0.0;
        } else {
            this.refundAmount = 0.0;
            this.additionalAmountDue = round2(-depositBalance);
        }

        this.finalPayableAmount = round2(totalAmount + lateFee);
        this.bookingStatus = "Completed";
        this.vehicle.availabilityStatus = true;
    }

    public void cancel() {
        this.cancellationFee = round2(totalAmount * CANCELLATION_FEE_RATE);
        this.refundAmount = round2((totalAmount - cancellationFee) + securityDeposit);
        this.finalPayableAmount = this.cancellationFee;
        this.bookingStatus = "Cancelled";
        this.vehicle.availabilityStatus = true;
    }

    public void displayBooking() {
        System.out.println("Booking ID       : " + bookingId);
        System.out.println("Customer         : " + customer.customerName + " (ID: " + customer.customerId + ")");
        System.out.println("Vehicle          : " + vehicle.brand + " " + vehicle.model + " (ID: " + vehicle.vehicleId + ")");
        System.out.println("Planned Days     : " + rentalDays);
        if ("Completed".equals(bookingStatus)) {
            System.out.println("Actual Days Used : " + actualReturnDays);
        }
        System.out.printf("Rental + GST     : Rs. %.2f%n", totalAmount);
        System.out.printf("Security Deposit : Rs. %.2f%n", securityDeposit);
        if (lateFee > 0) {
            System.out.printf("Late Fee         : Rs. %.2f%n", lateFee);
        }
        if ("Cancelled".equals(bookingStatus)) {
            System.out.printf("Cancellation Fee : Rs. %.2f%n", cancellationFee);
        }
        System.out.printf("Final Payable    : Rs. %.2f%n", finalPayableAmount);
        System.out.println("Booking Status   : " + bookingStatus);
        System.out.println("------------------------------------------");
    }

    public void printInvoice(String title) {
        String category = (vehicle instanceof LuxuryCar) ? "Luxury" : "Regular";
        double upfrontPaid = round2(totalAmount + securityDeposit);

        System.out.println("\n==========================================");
        System.out.println("         " + title);
        System.out.println("==========================================");
        System.out.printf("%-22s : %d%n", "Booking ID", bookingId);
        System.out.printf("%-22s : %s%n", "Booking Status", bookingStatus);
        System.out.printf("%-22s : %s (ID: %d)%n", "Customer", customer.customerName, customer.customerId);
        System.out.printf("%-22s : %s %s (%s, ID: %d)%n", "Vehicle",
                vehicle.brand, vehicle.model, category, vehicle.vehicleId);
        System.out.printf("%-22s : %d day(s)%n", "Planned Rental Days", rentalDays);
        if ("Completed".equals(bookingStatus)) {
            System.out.printf("%-22s : %d day(s)%n", "Actual Days Used", actualReturnDays);
        }
        System.out.println("------------------------------------------");
        System.out.printf("%-22s : Rs. %.2f%n", "Base Rent", baseRent);
        if (chauffeurChargesTotal > 0) {
            System.out.printf("%-22s : Rs. %.2f%n", "Chauffeur Charges", chauffeurChargesTotal);
        }
        System.out.printf("%-22s : Rs. %.2f%n", "Subtotal", subTotal);
        System.out.printf("%-22s : Rs. %.2f%n", "GST (18%)", gstAmount);
        System.out.printf("%-22s : Rs. %.2f%n", "Total Rental Amount", totalAmount);
        System.out.printf("%-22s : Rs. %.2f%n", "Security Deposit", securityDeposit);
        System.out.println("------------------------------------------");

        if ("Confirmed".equals(bookingStatus)) {
            System.out.printf("%-22s : Rs. %.2f%n", "Total Paid Upfront", upfrontPaid);
        } else if ("Completed".equals(bookingStatus)) {
            int lateDays = Math.max(0, actualReturnDays - rentalDays);
            System.out.printf("%-22s : %d day(s)%n", "Late Days", lateDays);
            System.out.printf("%-22s : Rs. %.2f%n", "Late Fee (incl. 20%)", lateFee);
            System.out.printf("%-22s : Rs. %.2f%n", "Final Payable Amount", finalPayableAmount);
            System.out.printf("%-22s : Rs. %.2f%n", "Deposit Refunded", refundAmount);
            System.out.printf("%-22s : Rs. %.2f%n", "Additional Due", additionalAmountDue);
        } else if ("Cancelled".equals(bookingStatus)) {
            System.out.printf("%-22s : Rs. %.2f%n", "Cancellation Fee (10%)", cancellationFee);
            System.out.printf("%-22s : Rs. %.2f%n", "Security Deposit Back", securityDeposit);
            System.out.printf("%-22s : Rs. %.2f%n", "Final Payable Amount", finalPayableAmount);
            System.out.printf("%-22s : Rs. %.2f%n", "Total Refund Amount", refundAmount);
        }
        System.out.println("==========================================");
    }

    static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
