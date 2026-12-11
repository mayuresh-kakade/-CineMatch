package com.cinematch.controller;

import com.cinematch.dto.RatingAnalyticsResponse;
import com.cinematch.service.RatingAnalyticsService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class RatingAnalyticsController {

    private final RatingAnalyticsService analyticsService;

    public RatingAnalyticsController(
            RatingAnalyticsService analyticsService) {

        this.analyticsService = analyticsService;
    }

    // Get rating summary of a particular movie
    @GetMapping("/movie/{movieId}")
    public ResponseEntity<RatingAnalyticsResponse> getMovieSummary(
            @PathVariable Long movieId) {

        return ResponseEntity.ok(
                analyticsService.getMovieSummary(movieId)
        );
    }

    // Get highest-rated movies
    @GetMapping("/top-rated")
    public ResponseEntity<List<RatingAnalyticsResponse>> getTopRatedMovies() {

        return ResponseEntity.ok(
                analyticsService.getTopRatedMovies()
        );
    }

    // Get most popular movies
    @GetMapping("/popular")
    public ResponseEntity<List<RatingAnalyticsResponse>> getMostPopularMovies() {

        return ResponseEntity.ok(
                analyticsService.getMostPopularMovies()
        );
    }
}