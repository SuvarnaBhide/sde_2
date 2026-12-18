package vehicle;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import reservation.DateInterval;
import reservation.Reservation;
import reservation.ReservationRepo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
public class VehicleInventoryManager {

    private final ConcurrentMap<Integer, Vehicle> vehicles = new ConcurrentHashMap<>();
    private final ConcurrentMap<Integer, List<Integer>> vehicleBookingIds = new ConcurrentHashMap<>();
    private final ConcurrentMap<Integer, ReentrantLock> vehicleLocks = new ConcurrentHashMap<>();
    private ReservationRepo reservationRepo;

    public void addVehicle(Vehicle vehicle) {
        vehicles.put(vehicle.id, vehicle);
    }

    public Vehicle getVehicle(int id) {
        return vehicles.get(id);
    }

    boolean isAvailable(int id, LocalDate from, LocalDate to) {
        Vehicle vehicle = vehicles.get(id);
        if (vehicle == null) return false;
        if (vehicle.status == VehicleStatus.MAINTENANCE) return false;

        DateInterval requested = new DateInterval(from, to);

        List<Integer> reservationIDs = vehicleBookingIds.get(id);
        if (reservationIDs == null || reservationIDs.isEmpty()) return true;
        for(int reservationID : reservationIDs) {
            Reservation reservation = reservationRepo.findById(reservationID);
            LocalDate bookedFrom = reservation.getBookedFrom();
            LocalDate bookedTill = reservation.getBookTill();
            DateInterval bookedInterval = new DateInterval(bookedFrom, bookedTill);
            if (bookedInterval.overlaps(requested)) return false;
        }

        return true;
    }

    public boolean reserve(int vehicleId, int reservationId, LocalDate from, LocalDate to) {
        ReentrantLock lock = lockVehicle(vehicleId);
        lock.lock();
        try {
            if (!isAvailable(vehicleId, from, to)) return false;
            vehicleBookingIds.putIfAbsent(vehicleId, new ArrayList<>());
            vehicleBookingIds.get(vehicleId).add(reservationId);
            vehicles.get(vehicleId).setStatus(VehicleStatus.BOOKED);
            return true;
        } finally {
            lock.unlock();
        }
    }

    public void release(int vehicleId, int reservationId) {
        ReentrantLock lock = lockVehicle(vehicleId);
        lock.lock();
        try {
            List<Integer> ids = vehicleBookingIds.get(vehicleId);
            if (ids != null) ids.remove(Integer.valueOf(reservationId));

            // if no more bookings -> mark as available
            List<Integer> stillBooked = vehicleBookingIds.get(vehicleId);
            if (stillBooked == null || stillBooked.isEmpty()) {
                vehicles.get(vehicleId).setStatus(VehicleStatus.AVAILABLE);
            }

        } finally {
            lock.unlock();
        }
    }

    public List<Vehicle> getAvailableVehicles(VehicleType vehicleType, LocalDate from, LocalDate to) {
        return vehicles.values().stream()
                .filter(v -> v.type == vehicleType)
                .filter(v -> isAvailable(v.id, from, to))
                .collect(Collectors.toList());
    }

    private ReentrantLock lockVehicle(int id) {
        vehicleLocks.putIfAbsent(id, new ReentrantLock());
        return vehicleLocks.get(id);
    }
}
