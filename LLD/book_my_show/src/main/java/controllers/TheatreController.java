package controllers;

import entities.Movie;
import entities.Show;
import entities.Theatre;
import enums.City;
import lombok.Data;
import service.TheatreService;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Data
public class TheatreController {
    private final TheatreService service;

    public TheatreController() {
        service = new TheatreService();
    }

    public void addTheatre(Theatre theatre) {
        service.addTheatre(theatre);
    }
    public Set<Movie> getMovies(City city, LocalDate date) {
        return service.getMovies(city, date);
    }
    public List<Theatre> getTheatres(City city, Movie movie, LocalDate date) {
        return service.getTheatres(city, movie, date);
    }
    public List<Show> getShows(Movie movie, LocalDate date, Theatre theatre) {
        return service.getShows(movie, date, theatre);
    }
}
