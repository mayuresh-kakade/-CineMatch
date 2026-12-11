package com.cinematch.controller;

import com.cinematch.dto.PersonalizedRecommendationResponse;
import com.cinematch.dto.RecommendationResponse;
import com.cinematch.service.HybridRecommendationService;
import com.cinematch.service.RecommendationService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final HybridRecommendationService hybridRecommendationService;
    public RecommendationController(
            RecommendationService recommendationService,
            HybridRecommendationService hybridRecommendationService) {

        this.recommendationService = recommendationService;
        this.hybridRecommendationService = hybridRecommendationService;
    }

    @GetMapping("/{movieId}")
    public ResponseEntity<List<RecommendationResponse>> getRecommendations(
            @PathVariable Long movieId) {

        List<RecommendationResponse> recommendations =
                recommendationService.getRecommendations(movieId);

        return ResponseEntity.ok(recommendations);
    }
    @GetMapping("/personalized")
    public ResponseEntity<List<PersonalizedRecommendationResponse>>
    getPersonalizedRecommendations(Authentication authentication) {

        List<PersonalizedRecommendationResponse> recommendations =
                hybridRecommendationService.getPersonalizedRecommendations(
                        authentication.getName()
                );

        return ResponseEntity.ok(recommendations);
    }
}