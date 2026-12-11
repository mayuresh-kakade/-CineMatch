
package com.cinematch.repository;

import com.cinematch.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    Optional<Movie> findByImdbId(String imdbId);

    List<Movie> findByTitleContainingIgnoreCase(String title);

    List<Movie> findTop10ByOrderByCreatedAtDesc();

    List<Movie> findByFranchiseIgnoreCase(String franchise);
}
