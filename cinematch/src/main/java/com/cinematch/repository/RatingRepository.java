package com.cinematch.repository;

import com.cinematch.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    Optional<Rating> findByUserIdAndMovieId(
            Long userId,
            Long movieId
    );

    List<Rating> findByMovieId(Long movieId);

    List<Rating> findByUserId(Long userId);

    long countByMovieId(Long movieId);

    @Query("""
    SELECT r.movieId, AVG(r.rating), COUNT(r)
    FROM Rating r
    GROUP BY r.movieId
    HAVING COUNT(r) >= :minRatings
    ORDER BY AVG(r.rating) DESC
""")
    List<Object[]> findTopRatedMovies(
            @Param("minRatings") long minRatings
    );

    @Query("""
    SELECT r.movieId, AVG(r.rating), COUNT(r)
    FROM Rating r
    GROUP BY r.movieId
    ORDER BY COUNT(r) DESC
""")
    List<Object[]> findMostPopularMovies();
}