package com.lld.parking_lot.parkinglot;

import com.lld.parking_lot.entity.Ticket;
import com.lld.parking_lot.entity.Vehicle;
import com.lld.parking_lot.payment.Payment;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class ParkingLot {

    private final ParkingBuilding building;
    private final EntranceGate entranceGate;
    private final ExitGate exitGate;

    public Ticket vehicleArrives(Vehicle vehicle) {
        return entranceGate.enter(building, vehicle);
    }

    public void vehicleExits(Ticket ticket, Payment payment) {
        exitGate.completeExit(building, ticket, payment);
    }
}
