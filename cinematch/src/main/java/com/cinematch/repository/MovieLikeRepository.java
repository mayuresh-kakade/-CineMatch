
package com.cinematch.repository;

import com.cinematch.entity.MovieLike;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MovieLikeRepository
        extends JpaRepository<MovieLike, Long> {

    Optional<MovieLike> findByUserUserIdAndMovieMovieId(
            Long userId, Long movieId
    );

    List<MovieLike> findByUserUserId(Long userId);

    void deleteByUserUserIdAndMovieMovieId(
            Long userId, Long movieId
    );
}
