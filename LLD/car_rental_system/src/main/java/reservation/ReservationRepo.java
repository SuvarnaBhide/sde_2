package reservation;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class ReservationRepo {
    Map<Integer, Reservation> reservations = new ConcurrentHashMap<>();

    public void save(Reservation reservation) {
        reservations.put(reservation.getId(), reservation);
    }

    public Reservation findById(int id) {
        return Optional.ofNullable(reservations.get(id)).orElseThrow(() -> new RuntimeException("RESERVATION NOT FOUND"));
    }

    public void remove(int reservationId) {
        reservations.remove(reservationId);
    }

    public Map<Integer, Reservation> getAll() {
        return reservations;
    }
}
