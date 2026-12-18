package com.lld.parking_lot.parkinglot;

import com.lld.parking_lot.entity.ParkingSpot;
import com.lld.parking_lot.entity.Ticket;
import com.lld.parking_lot.entity.Vehicle;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
public class ParkingBuilding {
    private final List<ParkingLevel> levels;

    Ticket allocate(Vehicle vehicle) {
        for (ParkingLevel level : levels) {
            if (level.hasAvailability(vehicle.getVehicleType())) {
                ParkingSpot spot = level.park(vehicle.getVehicleType());
                if (spot != null) {
                    Ticket ticket = new Ticket(vehicle, level, spot, LocalDateTime.now());
                    System.out.println("Parking allocated at level: "
                            + level.getLevelNumber()
                            + " spot: " + spot.getSpotId());
                    return ticket;
                }
            }
        }
        throw new RuntimeException("Parking Full");
    }

    void release(Ticket ticket) {
        ticket.getLevel()
                .unPark(ticket.getVehicle().getVehicleType(), ticket.getSpot());
    }
}
