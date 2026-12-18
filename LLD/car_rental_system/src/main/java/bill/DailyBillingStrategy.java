package bill;


import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import reservation.Reservation;
import vehicle.Vehicle;
import vehicle.VehicleInventoryManager;

import java.time.temporal.ChronoUnit;
import java.util.concurrent.atomic.AtomicInteger;

@AllArgsConstructor
public class DailyBillingStrategy implements BillingStrategy {

    private final VehicleInventoryManager vehicleInventoryManager;
    private final AtomicInteger idGenerator = new AtomicInteger(5000);

    @Override
    public Bill generate(Reservation reservation) {
        long days = ChronoUnit.DAYS.between(reservation.getBookedFrom(), reservation.getBookTill()) + 1;
        Vehicle vehicle = vehicleInventoryManager.getVehicle(reservation.getVehicleId());
        double rate = vehicle.getDailyRentCost();
        double total = days * rate;
        return new Bill(idGenerator.getAndIncrement(), reservation.getId(), total, false);
    }
}
