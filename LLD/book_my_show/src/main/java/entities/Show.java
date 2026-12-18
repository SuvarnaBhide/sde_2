package entities;

import enums.SeatStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

@Data
public class Show {
    private final Movie movie;
    private final LocalDate date;
    private final LocalTime startTime;

    private final Map<Integer, SeatStatus> seatStatusMap = new HashMap<>();
    private final Map<Integer, ReentrantLock> seatLocks = new HashMap<>();

    public Show(Movie movie, Screen screen, LocalDate date, LocalTime time) {
        this.movie = movie;
        this.date = date;
        this.startTime = time;
        screen.getSeats().forEach(seat -> {
            seatStatusMap.put(seat.getId(), SeatStatus.AVAILABLE);
            seatLocks.put(seat.getId(), new ReentrantLock());
        });
    }

    public boolean lockSeats(List<Integer> seatIds) {
        List<Integer> sortedSeatIds = new ArrayList<>(seatIds);
        Collections.sort(sortedSeatIds);

        List<ReentrantLock> acquiredLocks = new ArrayList<>();
        try {
            // Phase 1 - acquire all locks
            sortedSeatIds.forEach(seatId -> {
                ReentrantLock lock = seatLocks.get(seatId);
                lock.lock();
                acquiredLocks.add(lock);
            });

            // Phase 2 - validate availability
            if (isAnySeatUnavailable(sortedSeatIds)) return false;

            // Phase 3 - Mark Locked
            sortedSeatIds.forEach(seatId -> seatStatusMap.put(seatId, SeatStatus.LOCKED));
            return true;
        } finally {
            // Phase 4 - release locks
            acquiredLocks.forEach(ReentrantLock::unlock);
        }
    }

    private boolean isAnySeatUnavailable(List<Integer> seatIds) {
        return seatIds.stream().anyMatch(seatId -> seatStatusMap.get(seatId) != SeatStatus.AVAILABLE);
    }

    public void confirmSeats(List<Integer> seatIds) {
        seatIds.forEach(seatId -> seatStatusMap.put(seatId, SeatStatus.BOOKED));
    }

    public void releaseSeats(List<Integer> seatIds) {
        seatIds.forEach(seatId -> seatStatusMap.put(seatId, SeatStatus.AVAILABLE));
    }
}
