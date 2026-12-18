package service;

import entities.Booking;
import entities.Payment;
import entities.Show;
import entities.User;
import enums.PaymentStatus;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BookingService {
    private final Map<UUID, Booking> bookings = new HashMap<>();

    public Booking getBooking(UUID id) {
        return bookings.get(id);
    }

    public List<Booking> getUserBookings(User user) {
        return bookings.values().stream().filter(booking -> booking.getUser().equals(user)).toList();
    }

    public Booking book(User user, Show show, List<Integer> seatIds) {
        if (!show.lockSeats(seatIds)) throw new RuntimeException("SEAT UNAVAILABLE");
        Payment payment = new Payment(100).pay();
        if (payment.isPaid()) {
            show.confirmSeats(seatIds);
            Booking booking =  new Booking(UUID.randomUUID(), user, show, seatIds, payment);
            bookings.put(booking.getId(), booking);
            return booking;
        }
        else {
            show.releaseSeats(seatIds);
            throw new RuntimeException("PAYMENT FAILED");
        }
    }
}
