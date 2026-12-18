package com.lld.parking_lot.strategy;

import com.lld.parking_lot.entity.ParkingSpot;

import java.util.List;

public interface ParkingSpotLookupStrategy {
    ParkingSpot selectSpot(List<ParkingSpot> spots);
}
