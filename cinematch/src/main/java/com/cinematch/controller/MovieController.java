package com.cinematch.controller;

import com.cinematch.entity.Movie;
import com.cinematch.service.MovieService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.cinematch.dto.OmdbResponse;
import com.cinematch.service.OmdbService;
import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieService movieService;
    private final OmdbService omdbService;
    public MovieController(MovieService movieService, OmdbService omdbService) {
        this.movieService = movieService;
        this.omdbService = omdbService;
    }

    // Add movie
    @PostMapping
    public ResponseEntity<Movie> addMovie(@RequestBody Movie movie) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(movieService.addMovie(movie));
    }

    // Get all movies
    @GetMapping
    public ResponseEntity<List<Movie>> getAllMovies() {
        return ResponseEntity.ok(movieService.getAllMovies());
    }

    // Get movie by ID
    @GetMapping("/{id}")
    public ResponseEntity<Movie> getMovieById(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.getMovieById(id));
    }

    // Update movie
    @PutMapping("/{id}")
    public ResponseEntity<Movie> updateMovie(
            @PathVariable Long id,
            @RequestBody Movie movie) {

        return ResponseEntity.ok(
                movieService.updateMovie(id, movie));
    }

    // Delete movie
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMovie(@PathVariable Long id) {

        movieService.deleteMovie(id);

        return ResponseEntity.ok("Movie deleted successfully");
    }

    // Search movie
    @GetMapping("/search")
    public ResponseEntity<List<Movie>> searchMovies(
            @RequestParam String title) {

        return ResponseEntity.ok(movieService.searchMovies(title));
    }
    @GetMapping("/omdb")
    public ResponseEntity<OmdbResponse> searchMovieFromOmdb(
            @RequestParam String title) {

        OmdbResponse response = omdbService.searchMovie(title);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/omdb/save")
    public Movie saveMovieFromOmdb(@RequestParam String imdbId) {

        return movieService.saveMovieFromOmdb(imdbId);
    }
    @GetMapping("/discover/{franchise}")
    public List<Movie> discoverFranchiseMovies(
            @PathVariable String franchise) {

        return movieService.discoverFranchiseMovies(franchise);
    }

}