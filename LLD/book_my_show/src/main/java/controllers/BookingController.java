package controllers;

import entities.Booking;
import entities.Show;
import entities.User;
import service.BookingService;

import java.util.List;
import java.util.UUID;

public class BookingController {
    BookingService service;

    public BookingController() {
        service = new BookingService();
    }

    public Booking book(User user, Show show, List<Integer> seats) {
        return service.book(user, show, seats);
    }

    public Booking getBooking(UUID id) {
        return service.getBooking(id);
    }

    public List<Booking> getUserBookings(User user) {
        return service.getUserBookings(user);
    }
}
