package com.lld.parking_lot.parkinglot;

import com.lld.parking_lot.entity.Ticket;
import com.lld.parking_lot.entity.Vehicle;

public class EntranceGate {
    public Ticket enter(ParkingBuilding building, Vehicle vehicle) {
        return building.allocate(vehicle);
    }
}
