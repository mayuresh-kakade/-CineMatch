package com.cinematch.controller;

import com.cinematch.dto.RatingRequest;
import com.cinematch.entity.Rating;
import com.cinematch.service.RatingService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping("/{movieId}")
    public ResponseEntity<Rating> addRating(
            @PathVariable Long movieId,
            @RequestBody RatingRequest request,
            Authentication authentication) {

        Rating rating = ratingService.addOrUpdateRating(
                movieId,
                authentication.getName(),
                request
        );

        return ResponseEntity.ok(rating);
    }

    @PutMapping("/{movieId}")
    public ResponseEntity<Rating> updateRating(
            @PathVariable Long movieId,
            @RequestBody RatingRequest request,
            Authentication authentication) {

        Rating rating = ratingService.addOrUpdateRating(
                movieId,
                authentication.getName(),
                request
        );

        return ResponseEntity.ok(rating);
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<Rating>> getMovieRatings(
            @PathVariable Long movieId) {

        return ResponseEntity.ok(
                ratingService.getMovieRatings(movieId)
        );
    }

    @GetMapping("/my")
    public ResponseEntity<List<Rating>> getMyRatings(
            Authentication authentication) {

        return ResponseEntity.ok(
                ratingService.getMyRatings(
                        authentication.getName()
                )
        );
    }
}