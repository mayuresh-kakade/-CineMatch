
package com.cinematch.controller;

import com.cinematch.dto.RecommendationResponse;
import com.cinematch.entity.User;
import com.cinematch.repository.UserRepository;
import com.cinematch.service.RecommendationService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final UserRepository userRepository;

    public RecommendationController(
            RecommendationService recommendationService,
            UserRepository userRepository) {

        this.recommendationService = recommendationService;
        this.userRepository = userRepository;
    }

    // Recommendations based on one movie
    @GetMapping("/{movieId}")
    public ResponseEntity<List<RecommendationResponse>> getRecommendations(
            @PathVariable Long movieId) {

        return ResponseEntity.ok(
                recommendationService.getRecommendations(movieId));
    }

    // Recommendations based on liked movies
    @GetMapping("/for-you")
    public ResponseEntity<List<RecommendationResponse>> getForYou(
            Authentication authentication) {

        User user = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        List<RecommendationResponse> recommendations =
                recommendationService.getRecommendationsForUser(
                        user.getUserId());

        return ResponseEntity.ok(recommendations);
    }
}
