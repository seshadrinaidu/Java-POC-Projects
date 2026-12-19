package com.CarRental;

public class LuxuryCar extends Car{
     int chauffeurCharges;
    public LuxuryCar(String brand, String model, double rentPerDay, int numberOfSeats,int chauffeurCharges) {
        super(brand, model, rentPerDay, numberOfSeats);
        this.chauffeurCharges=chauffeurCharges;
    }
    void showDetails(){
        System.out.println("Brand: "+brand);
        System.out.println("Model: "+model);
        System.out.println("Number Of Seats: "+numberOfSeats);
        System.out.println("Rent: "+rentPerDay);
        System.out.println("Chauffeur Charges: "+chauffeurCharges);
    }

    @Override
    double totalRent(int totalDays) {
        return super.totalRent(totalDays)+(chauffeurCharges*totalDays);
    }
}
