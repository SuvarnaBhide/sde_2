import controllers.BookingController;
import controllers.TheatreController;
import entities.*;
import enums.City;
import enums.SeatCategory;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class BookMyShowApp {

    private TheatreController theatreController;
    private BookingController bookingController;

    static void main() {
        BookMyShowApp app = new BookMyShowApp();
        app.init();
        app.start();
    }

    private List<Seat> createSeats() {
        List<Seat> seats = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            seats.add(new Seat(i, SeatCategory.SILVER));
        }
        return seats;
    }

    private void init() {
        theatreController = new TheatreController();
        bookingController = new BookingController();

        // 1 - Create mobies
        Movie ramayan = new Movie("RAMAYAN");
        Movie mahabharat = new Movie("MAHABHARAT");

        // 2 - Create Theatre -> Screen -> Seats
        Screen inoxScreen1 = new Screen(1, createSeats());
        Screen inoxScreen2 = new Screen(1, createSeats());
        Theatre inoxBangalore = new Theatre("INOX", City.BANGALORE, List.of(inoxScreen1, inoxScreen2));
        theatreController.addTheatre(inoxBangalore);

        Screen pvrScreen1 = new Screen(1, createSeats());
        Screen pvrScreen2 = new Screen(2, createSeats());
        Theatre pvrPune = new Theatre("PVR", City.PUNE, List.of(pvrScreen1, pvrScreen2));
        theatreController.addTheatre(pvrPune);

        // 3 - Create shows
        Show inoxRamayanMorning = new Show(ramayan, inoxScreen1, LocalDate.now(), LocalTime.of(10, 0));
        Show inoxRamayanNoon = new Show(ramayan, inoxScreen1, LocalDate.now(), LocalTime.of(13, 0));
        Show pvrMahabharatMorning = new Show(ramayan, inoxScreen1, LocalDate.now(), LocalTime.of(10, 0));
        Show pvrMahabharatEve = new Show(ramayan, inoxScreen1, LocalDate.now(), LocalTime.of(18, 0));

        // 4 - Attach shows to screen
        inoxScreen1.addShow(inoxRamayanMorning);
        inoxScreen2.addShow(inoxRamayanNoon);
        pvrScreen1.addShow(pvrMahabharatEve);
        pvrScreen2.addShow(pvrMahabharatMorning);
    }

    private void start() {
        User user = new User("1", "Suzie");
        City selectedCity = City.BANGALORE;
        LocalDate selectedDate = LocalDate.now();

        Set<Movie> allMovies = theatreController.getMovies(selectedCity, selectedDate);
        Movie selectedMovie = allMovies.iterator().next();

        List<Theatre> theatres = theatreController.getTheatres(selectedCity, selectedMovie, selectedDate);
        Theatre selectedTheatre = theatres.getFirst();

        List<Show> shows = theatreController.getShows(selectedMovie, selectedDate, selectedTheatre);
        Show selectedShow = shows.getFirst();

        List<Integer> selectedSeats = List.of(1,2,3);

        Booking booking = bookingController.book(user, selectedShow, selectedSeats);

        System.out.println("BOOKING SUCCESSFUL");
    }
}
