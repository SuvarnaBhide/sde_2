package service;

import entities.Movie;
import entities.Show;
import entities.Theatre;
import enums.City;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class TheatreService {
    private final Map<City, List<Theatre>> theatresByCity = new HashMap<>();

    public void addTheatre(Theatre theatre) {
        theatresByCity.computeIfAbsent(theatre.getCity(), c -> new ArrayList<>()).add(theatre);
    }

    public List<Theatre> getTheatres(City city, Movie movie, LocalDate date) {
        return theatresByCity.getOrDefault(city, List.of())
                .stream()
                .filter(theatre -> theatre
                        .getScreens()
                        .stream()
                        .anyMatch(screen -> screen
                                .getShows(date)
                                .stream()
                                .anyMatch(show -> show.getMovie().equals(movie))))
                .toList();
    }

    public Set<Movie> getMovies(City city, LocalDate date) {
        return theatresByCity.getOrDefault(city, List.of())
                .stream()
                .flatMap(theatre -> theatre.getScreens().stream())
                .flatMap(screen -> screen.getShows(date).stream())
                .map(Show::getMovie)
                .collect(Collectors.toSet());
    }

    public List<Show> getShows(Movie movie, LocalDate date, Theatre theatre) {
        return theatre.getScreens()
                .stream()
                .flatMap(screen -> screen.getShows(date).stream())
                .filter(show -> show.getMovie().equals(movie))
                .toList();
    }
}
