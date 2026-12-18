package com.lld.parking_lot.pricing;

import com.lld.parking_lot.entity.Ticket;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class CostComputation {
    private final PricingStrategy pricingStrategy;

    public double compute(Ticket ticket) {
        return pricingStrategy.calculate(ticket);
    }
}
