package com.cinematch.service;

import com.cinematch.dto.DashboardResponse;
import com.cinematch.dto.RatingAnalyticsResponse;
import com.cinematch.dto.PersonalizedRecommendationResponse;
import com.cinematch.entity.Movie;
import com.cinematch.repository.MovieRepository;
import com.cinematch.repository.RatingRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardService {

    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;
    private final RatingAnalyticsService analyticsService;
    private final HybridRecommendationService hybridService;

    public DashboardService(
            MovieRepository movieRepository,
            RatingRepository ratingRepository,
            RatingAnalyticsService analyticsService,
            HybridRecommendationService hybridService) {

        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
        this.analyticsService = analyticsService;
        this.hybridService = hybridService;
    }

    public DashboardResponse getDashboard(String email) {

        // 1. Trending movies
        // Movies with the highest average ratings,
        // requiring at least one rating.
        List<RatingAnalyticsResponse> trendingMovies =
                analyticsService.getTopRatedMovies()
                        .stream()
                        .limit(10)
                        .toList();

        // 2. Top-rated movies
        // Require at least two ratings to reduce single-rating bias.
        List<RatingAnalyticsResponse> topRatedMovies =
                ratingRepository.findTopRatedMovies(2)
                        .stream()
                        .limit(10)
                        .map(row -> {

                            Long movieId =
                                    ((Number) row[0]).longValue();

                            double average =
                                    ((Number) row[1]).doubleValue();

                            long count =
                                    ((Number) row[2]).longValue();

                            Movie movie = movieRepository.findById(movieId)
                                    .orElseThrow(() ->
                                            new RuntimeException("Movie not found"));

                            return new RatingAnalyticsResponse(
                                    movie.getMovieId(),
                                    movie.getTitle(),
                                    movie.getGenre(),
                                    average,
                                    count
                            );
                        })
                        .toList();

        // 3. Most popular movies
        List<RatingAnalyticsResponse> popularMovies =
                analyticsService.getMostPopularMovies()
                        .stream()
                        .limit(10)
                        .toList();

        // 4. Personalized recommendations
        List<PersonalizedRecommendationResponse> personalizedMovies;

        try {
            personalizedMovies =
                    hybridService.getPersonalizedRecommendations(email)
                            .stream()
                            .limit(10)
                            .toList();

        } catch (IllegalStateException exception) {
            // New users without ratings receive an empty list.
            personalizedMovies = List.of();
        }

        // 5. Recently added movies
        List<Movie> recentlyAddedMovies =
                movieRepository.findTop10ByOrderByCreatedAtDesc();

        // 6. Combine everything
        return new DashboardResponse(
                trendingMovies,
                topRatedMovies,
                popularMovies,
                personalizedMovies,
                recentlyAddedMovies
        );
    }
}