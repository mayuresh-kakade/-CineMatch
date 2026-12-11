package com.cinematch.service;

import com.cinematch.dto.RatingAnalyticsResponse;
import com.cinematch.entity.Movie;
import com.cinematch.repository.MovieRepository;
import com.cinematch.repository.RatingRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RatingAnalyticsService {

    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;

    public RatingAnalyticsService(
            RatingRepository ratingRepository,
            MovieRepository movieRepository) {

        this.ratingRepository = ratingRepository;
        this.movieRepository = movieRepository;
    }

    // Get rating summary for one movie
    public RatingAnalyticsResponse getMovieSummary(Long movieId) {

        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() ->
                        new RuntimeException("Movie not found"));

        List<Object[]> result =
                ratingRepository.findTopRatedMovies(1);

        for (Object[] row : result) {

            Long id = ((Number) row[0]).longValue();

            if (id.equals(movieId)) {

                double averageRating =
                        ((Number) row[1]).doubleValue();

                long totalRatings =
                        ((Number) row[2]).longValue();

                return new RatingAnalyticsResponse(
                        movie.getMovieId(),
                        movie.getTitle(),
                        movie.getGenre(),
                        averageRating,
                        totalRatings
                );
            }
        }

        return new RatingAnalyticsResponse(
                movie.getMovieId(),
                movie.getTitle(),
                movie.getGenre(),
                0.0,
                0
        );
    }

    // Get highest-rated movies
    public List<RatingAnalyticsResponse> getTopRatedMovies() {

        List<Object[]> results =
                ratingRepository.findTopRatedMovies(1);

        return convertResults(results);
    }

    // Get most popular movies
    public List<RatingAnalyticsResponse> getMostPopularMovies() {

        List<Object[]> results =
                ratingRepository.findMostPopularMovies();

        return convertResults(results);
    }

    // Convert database results into DTO objects
    private List<RatingAnalyticsResponse> convertResults(
            List<Object[]> results) {

        return results.stream()
                .map(row -> {

                    Long movieId =
                            ((Number) row[0]).longValue();

                    double averageRating =
                            ((Number) row[1]).doubleValue();

                    long totalRatings =
                            ((Number) row[2]).longValue();

                    Movie movie = movieRepository.findById(movieId)
                            .orElseThrow(() ->
                                    new RuntimeException("Movie not found"));

                    return new RatingAnalyticsResponse(
                            movie.getMovieId(),
                            movie.getTitle(),
                            movie.getGenre(),
                            averageRating,
                            totalRatings
                    );
                })
                .toList();
    }
}