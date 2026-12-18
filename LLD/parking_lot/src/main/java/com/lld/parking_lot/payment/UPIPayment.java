package com.lld.parking_lot.payment;

public class UPIPayment implements Payment {
    @Override
    public boolean pay(double amount) {
        System.out.println("Paying " + amount + " using UPI");
        return true;
    }
}
