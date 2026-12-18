package reservation;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import store.User;
import vehicle.VehicleInventoryManager;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

@Data
public class ReservationManager {
    private final VehicleInventoryManager inventoryManager;
    private final ReservationRepo reservationRepo;
    private final AtomicInteger idGenerator = new AtomicInteger(20000);

    public ReservationManager(VehicleInventoryManager inventory) {
        this.inventoryManager = inventory;
        reservationRepo = new ReservationRepo();
    }

    public Reservation createReservation(int vehicleId, User user, LocalDate from, LocalDate to, ReservationType type) {
        int reservationId = idGenerator.getAndIncrement();
        boolean reserved = inventoryManager.reserve(vehicleId, reservationId, from, to);
        if (!reserved)  throw new RuntimeException("VEHICLE NOT AVAILABLE FOR SELECTED DATES");
        Reservation reservation = new Reservation(reservationId, vehicleId, user.getId(), from, to, type, ReservationStatus.SCHEDULED);
        reservationRepo.save(reservation);
        return reservation;
    }

    public void cancelReservation(int id) {
        Reservation reservation = reservationRepo.findById(id);
        reservation.setStatus(ReservationStatus.CANCELLED);
        inventoryManager.release(reservation.getVehicleId(), reservation.getId());
    }

    public Reservation findById(int id) {
        return reservationRepo.findById(id);
    }

    public void startTrip(int id) {
        reservationRepo.findById(id).setStatus(ReservationStatus.IN_USE);
    }

    public void completeTrip(int reservationId) {
        Reservation reservation = reservationRepo.findById(reservationId);
        reservation.setStatus(ReservationStatus.COMPLETED);
        inventoryManager.release(reservation.getVehicleId(), reservation.getId());
    }

    public void remove(int reservationId) {
        reservationRepo.remove(reservationId);
    }
}
