package com.lld.parking_lot.pricing;

import com.lld.parking_lot.entity.Ticket;

public interface PricingStrategy {
    double calculate(Ticket ticket);
}
