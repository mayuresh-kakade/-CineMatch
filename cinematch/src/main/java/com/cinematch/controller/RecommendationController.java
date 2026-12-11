package com.cinematch.controller;

import com.cinematch.dto.RecommendationResponse;
import com.cinematch.service.RecommendationService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(
            RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping("/{movieId}")
    public ResponseEntity<List<RecommendationResponse>> getRecommendations(
            @PathVariable Long movieId) {

        List<RecommendationResponse> recommendations =
                recommendationService.getRecommendations(movieId);

        return ResponseEntity.ok(recommendations);
    }
}