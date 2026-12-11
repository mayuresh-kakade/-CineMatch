package com.cinematch.service;

import com.cinematch.dto.OmdbResponse;
import com.cinematch.entity.Movie;
import com.cinematch.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    // Add movie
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

    // Search movies
    public List<Movie> searchMovies(String title) {
        return movieRepository.findByTitleContainingIgnoreCase(title);
    }
    public Movie saveMovieFromOmdb(OmdbResponse response) {

        if (response == null || !"True".equalsIgnoreCase(response.getResponse())) {
            throw new RuntimeException("Movie not found in OMDb");
        }

        // Check whether movie already exists
        Movie existingMovie = movieRepository
                .findByImdbId(response.getImdbId())
                .orElse(null);

        if (existingMovie != null) {
            return existingMovie;
        }

        // Convert OMDb response into Movie entity
        Movie movie = new Movie();

        movie.setImdbId(response.getImdbId());
        movie.setTitle(response.getTitle());
        movie.setYear(response.getYear());
        movie.setGenre(response.getGenre());
        movie.setDirector(response.getDirector());
        movie.setActors(response.getActors());
        movie.setPlot(response.getPlot());
        movie.setPoster(response.getPoster());
        movie.setImdbRating(response.getImdbRating());

        return movieRepository.save(movie);
    }
}