package com.lld.parking_lot.payment;

public class CashPayment implements Payment {

    @Override
    public boolean pay(double amount) {
        System.out.println("Payment of " + amount + " made using cash.");
        return true;
    }
}
