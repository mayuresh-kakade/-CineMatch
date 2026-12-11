package com.cinematch.dto;

import com.cinematch.entity.Movie;
import java.util.List;

public class DashboardResponse {

    private List<RatingAnalyticsResponse> trendingMovies;
    private List<RatingAnalyticsResponse> topRatedMovies;
    private List<RatingAnalyticsResponse> popularMovies;
    private List<PersonalizedRecommendationResponse> personalizedRecommendations;
    private List<Movie> recentlyAddedMovies;

    public DashboardResponse(
            List<RatingAnalyticsResponse> trendingMovies,
            List<RatingAnalyticsResponse> topRatedMovies,
            List<RatingAnalyticsResponse> popularMovies,
            List<PersonalizedRecommendationResponse> personalizedRecommendations,
            List<Movie> recentlyAddedMovies) {

        this.trendingMovies = trendingMovies;
        this.topRatedMovies = topRatedMovies;
        this.popularMovies = popularMovies;
        this.personalizedRecommendations = personalizedRecommendations;
        this.recentlyAddedMovies = recentlyAddedMovies;
    }

    public List<RatingAnalyticsResponse> getTrendingMovies() {
        return trendingMovies;
    }

    public List<RatingAnalyticsResponse> getTopRatedMovies() {
        return topRatedMovies;
    }

    public List<RatingAnalyticsResponse> getPopularMovies() {
        return popularMovies;
    }

    public List<PersonalizedRecommendationResponse> getPersonalizedRecommendations() {
        return personalizedRecommendations;
    }

    public List<Movie> getRecentlyAddedMovies() {
        return recentlyAddedMovies;
    }
}