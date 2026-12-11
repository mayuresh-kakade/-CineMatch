package com.cinematch.service;

import com.cinematch.dto.RatingRequest;
import com.cinematch.entity.Movie;
import com.cinematch.entity.Rating;
import com.cinematch.entity.User;
import com.cinematch.repository.MovieRepository;
import com.cinematch.repository.RatingRepository;
import com.cinematch.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RatingService {

    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;

    public RatingService(
            RatingRepository ratingRepository,
            MovieRepository movieRepository,
            UserRepository userRepository) {

        this.ratingRepository = ratingRepository;
        this.movieRepository = movieRepository;
        this.userRepository = userRepository;
    }

    public Rating addOrUpdateRating(
            Long movieId,
            String email,
            RatingRequest request) {

        if (request.getRating() < 1 || request.getRating() > 5) {
            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5"
            );
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() ->
                        new RuntimeException("Movie not found"));

        Rating rating = ratingRepository
                .findByUserIdAndMovieId(
                        user.getUserId(),
                        movie.getMovieId()
                )
                .orElse(new Rating());

        rating.setUserId(user.getUserId());
        rating.setMovieId(movie.getMovieId());
        rating.setRating(request.getRating());
        rating.setReview(request.getReview());

        return ratingRepository.save(rating);
    }

    public List<Rating> getMovieRatings(Long movieId) {

        if (!movieRepository.existsById(movieId)) {
            throw new RuntimeException("Movie not found");
        }

        return ratingRepository.findByMovieId(movieId);
    }

    public List<Rating> getMyRatings(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return ratingRepository.findByUserId(user.getUserId());
    }
}