package com.lld.parking_lot.parkinglot;

import com.lld.parking_lot.entity.Ticket;
import com.lld.parking_lot.payment.Payment;
import com.lld.parking_lot.pricing.CostComputation;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class ExitGate {
    private final CostComputation computation;
    public void completeExit(ParkingBuilding building, Ticket ticket, Payment payment) {
        double amount = calculatePrice(ticket);
        boolean success = payment.pay(amount);
        if (!success) {
            throw new RuntimeException("Payment failed. Cannot exit the parking lot.");
        }
    }

    private double calculatePrice(Ticket ticket) {
        return computation.compute(ticket);
    }
}
