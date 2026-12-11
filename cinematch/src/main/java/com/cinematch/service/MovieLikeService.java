
package com.cinematch.service;

import com.cinematch.entity.Movie;
import com.cinematch.entity.MovieLike;
import com.cinematch.entity.User;
import com.cinematch.repository.MovieLikeRepository;
import com.cinematch.repository.MovieRepository;
import com.cinematch.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieLikeService {

    private final MovieLikeRepository movieLikeRepository;
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;

    public MovieLikeService(
            MovieLikeRepository movieLikeRepository,
            MovieRepository movieRepository,
            UserRepository userRepository) {

        this.movieLikeRepository = movieLikeRepository;
        this.movieRepository = movieRepository;
        this.userRepository = userRepository;
    }

    // Like a movie
    public void likeMovie(String email, Long movieId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() ->
                        new RuntimeException("Movie not found"));

        boolean alreadyLiked =
                movieLikeRepository
                        .findByUserUserIdAndMovieMovieId(
                                user.getUserId(), movieId)
                        .isPresent();

        if (!alreadyLiked) {

            MovieLike movieLike = new MovieLike();

            movieLike.setUser(user);
            movieLike.setMovie(movie);

            movieLikeRepository.save(movieLike);
        }
    }

    // Unlike a movie
    public void unlikeMovie(String email, Long movieId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        movieLikeRepository.deleteByUserUserIdAndMovieMovieId(
                user.getUserId(), movieId);
    }

    // Get all liked movies
    public List<Movie> getLikedMovies(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return movieLikeRepository
                .findByUserUserId(user.getUserId())
                .stream()
                .map(MovieLike::getMovie)
                .toList();
    }
}
