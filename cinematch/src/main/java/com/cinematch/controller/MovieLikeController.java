
package com.cinematch.controller;

import com.cinematch.entity.Movie;
import com.cinematch.service.MovieLikeService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/likes")
public class MovieLikeController {

    private final MovieLikeService movieLikeService;

    public MovieLikeController(MovieLikeService movieLikeService) {
        this.movieLikeService = movieLikeService;
    }

    // Like a movie
    @PostMapping("/{movieId}")
    public ResponseEntity<?> likeMovie(
            @PathVariable Long movieId,
            Authentication authentication) {

        movieLikeService.likeMovie(
                authentication.getName(), movieId);

        return ResponseEntity.ok(
                Map.of("message", "Movie liked successfully"));
    }

    // Unlike a movie
    @DeleteMapping("/{movieId}")
    public ResponseEntity<?> unlikeMovie(
            @PathVariable Long movieId,
            Authentication authentication) {

        movieLikeService.unlikeMovie(
                authentication.getName(), movieId);

        return ResponseEntity.ok(
                Map.of("message", "Movie unliked successfully"));
    }

    // Get liked movies
    @GetMapping
    public ResponseEntity<List<Movie>> getLikedMovies(
            Authentication authentication) {

        return ResponseEntity.ok(
                movieLikeService.getLikedMovies(
                        authentication.getName()));
    }
}
