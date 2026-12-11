package com.cinematch.dto;

public class RatingAnalyticsResponse {

    private Long movieId;
    private String title;
    private String genre;
    private double averageRating;
    private long totalRatings;

    public RatingAnalyticsResponse(
            Long movieId,
            String title,
            String genre,
            double averageRating,
            long totalRatings) {

        this.movieId = movieId;
        this.title = title;
        this.genre = genre;
        this.averageRating = averageRating;
        this.totalRatings = totalRatings;
    }

    public Long getMovieId() {
        return movieId;
    }

    public String getTitle() {
        return title;
    }

    public String getGenre() {
        return genre;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public long getTotalRatings() {
        return totalRatings;
    }
}