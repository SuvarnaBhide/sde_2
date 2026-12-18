package com.lld.parking_lot.pricing;

import com.lld.parking_lot.entity.Ticket;

public class FixedPricingStrategy implements PricingStrategy {

    @Override
    public double calculate(Ticket ticket) {
        return 100;
    }
}
