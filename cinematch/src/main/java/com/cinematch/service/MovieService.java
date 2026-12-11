
package com.cinematch.service;

import com.cinematch.dto.OmdbMovie;
import com.cinematch.entity.Movie;
import com.cinematch.repository.MovieRepository;
import java.util.ArrayList;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieService {

    private final MovieRepository movieRepository;
    private final OmdbService omdbService;

    public MovieService(
            MovieRepository movieRepository,
            OmdbService omdbService) {

        this.movieRepository = movieRepository;
        this.omdbService = omdbService;
    }

    // Add movie manually
    public Movie addMovie(Movie movie) {
        return movieRepository.save(movie);
    }

    // Get all movies
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    // Get movie by ID
    public Movie getMovieById(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Movie not found"));
    }

    // Update movie
    public Movie updateMovie(Long id, Movie updatedMovie) {

        Movie existingMovie = getMovieById(id);

        existingMovie.setTitle(updatedMovie.getTitle());
        existingMovie.setYear(updatedMovie.getYear());
        existingMovie.setGenre(updatedMovie.getGenre());
        existingMovie.setDirector(updatedMovie.getDirector());
        existingMovie.setActors(updatedMovie.getActors());
        existingMovie.setPlot(updatedMovie.getPlot());
        existingMovie.setPoster(updatedMovie.getPoster());
        existingMovie.setImdbRating(updatedMovie.getImdbRating());

        return movieRepository.save(existingMovie);
    }

    // Delete movie
    public void deleteMovie(Long id) {

        Movie movie = getMovieById(id);
        movieRepository.delete(movie);
    }

    // Search movies in MySQL
    public List<Movie> searchMovies(String title) {
        return movieRepository.findByTitleContainingIgnoreCase(title);
    }

    // Save movie with complete OMDb details
    public Movie saveMovieFromOmdb(String imdbId) {

        if (imdbId == null || imdbId.trim().isEmpty()) {
            throw new RuntimeException("IMDb ID is required");
        }

        // Fetch complete movie details from OMDb
        OmdbMovie details = omdbService.getMovieDetails(imdbId);

        if (details == null ||
                "False".equalsIgnoreCase(details.getResponse())) {

            throw new RuntimeException(
                    details != null && details.getError() != null
                            ? details.getError()
                            : "Movie not found in OMDb"
            );
        }

        // Check whether movie already exists in MySQL
        Movie movie = movieRepository
                .findByImdbId(details.getImdbId())
                .orElseGet(Movie::new);

        // Save complete movie information
        movie.setImdbId(details.getImdbId());
        movie.setTitle(details.getTitle());
        movie.setYear(details.getYear());
        movie.setPoster(details.getPoster());
        movie.setGenre(details.getGenre());
        movie.setDirector(details.getDirector());
        movie.setActors(details.getActors());
        movie.setPlot(details.getPlot());
        movie.setImdbRating(details.getImdbRating());

        return movieRepository.save(movie);
    }

    public List<Movie> discoverFranchiseMovies(String franchise) {

        if (franchise == null || franchise.isBlank()) {
            return List.of();
        }

        List<Movie> savedMovies = new ArrayList<>();

        for (int page = 1; page <= 2; page++) {

            var response = omdbService.searchMovie(franchise, page);

            if (response == null ||
                    !"True".equalsIgnoreCase(response.getResponse()) ||
                    response.getSearch() == null) {
                break;
            }

            for (var result : response.getSearch()) {

                if (result.getImdbId() == null ||
                        result.getImdbId().isBlank()) {
                    continue;
                }

                if (movieRepository.findByImdbId(result.getImdbId()).isPresent()) {
                    continue;
                }

                var details = omdbService.getMovieDetails(result.getImdbId());

                if (details == null ||
                        !"True".equalsIgnoreCase(details.getResponse())) {
                    continue;
                }

                Movie movie = new Movie();

                movie.setImdbId(details.getImdbId());
                movie.setTitle(details.getTitle());
                movie.setYear(details.getYear());
                movie.setPoster(details.getPoster());
                movie.setGenre(details.getGenre());
                movie.setDirector(details.getDirector());
                movie.setActors(details.getActors());
                movie.setPlot(details.getPlot());
                movie.setImdbRating(details.getImdbRating());
                movie.setFranchise(franchise);

                savedMovies.add(movieRepository.save(movie));
            }
        }

        return savedMovies;
    }

}
