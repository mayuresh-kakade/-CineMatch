package com.cinematch.dto;

public class RecommendationResponse {

    private Long movieId;
    private String title;
    private String genre;
    private String plot;
    private String poster;
    private String imdbRating;
    private double similarityScore;

    public RecommendationResponse(
            Long movieId,
            String title,
            String genre,
            String plot,
            String poster,
            String imdbRating,
            double similarityScore) {

        this.movieId = movieId;
        this.title = title;
        this.genre = genre;
        this.plot = plot;
        this.poster = poster;
        this.imdbRating = imdbRating;
        this.similarityScore = similarityScore;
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

    public String getPlot() {
        return plot;
    }

    public String getPoster() {
        return poster;
    }

    public String getImdbRating() {
        return imdbRating;
    }

    public double getSimilarityScore() {
        return similarityScore;
    }
}