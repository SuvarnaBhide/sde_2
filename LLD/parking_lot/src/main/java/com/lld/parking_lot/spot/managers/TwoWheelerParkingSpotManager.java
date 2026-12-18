package com.lld.parking_lot.spot.managers;

import com.lld.parking_lot.entity.ParkingSpot;
import com.lld.parking_lot.strategy.ParkingSpotLookupStrategy;

import java.util.List;

public class TwoWheelerParkingSpotManager extends ParkingSpotManager {
    public TwoWheelerParkingSpotManager(List<ParkingSpot> spots, ParkingSpotLookupStrategy strategy) {
        super(spots, strategy);
    }
}
