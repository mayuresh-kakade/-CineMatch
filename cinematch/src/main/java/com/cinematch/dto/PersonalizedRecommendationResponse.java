package com.cinematch.dto;

public class PersonalizedRecommendationResponse {

    private Long movieId;
    private String title;
    private String genre;
    private String plot;
    private String poster;
    private String imdbRating;

    private double contentScore;
    private double averageRating;
    private double hybridScore;

    public PersonalizedRecommendationResponse(
            Long movieId,
            String title,
            String genre,
            String plot,
            String poster,
            String imdbRating,
            double contentScore,
            double averageRating,
            double hybridScore) {

        this.movieId = movieId;
        this.title = title;
        this.genre = genre;
        this.plot = plot;
        this.poster = poster;
        this.imdbRating = imdbRating;
        this.contentScore = contentScore;
        this.averageRating = averageRating;
        this.hybridScore = hybridScore;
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

    public double getContentScore() {
        return contentScore;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public double getHybridScore() {
        return hybridScore;
    }
}