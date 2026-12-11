package com.cinematch.service;

import com.cinematch.dto.PersonalizedRecommendationResponse;
import com.cinematch.entity.Movie;
import com.cinematch.entity.Rating;
import com.cinematch.entity.User;
import com.cinematch.repository.MovieRepository;
import com.cinematch.repository.RatingRepository;
import com.cinematch.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class HybridRecommendationService {

    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;

    private static final Set<String> STOP_WORDS = Set.of(
            "the", "is", "and", "a", "an", "of", "in",
            "to", "for", "on", "with", "by", "at",
            "from", "as", "it", "its", "this", "that",
            "he", "she", "they", "we", "you", "are",
            "was", "were", "be", "been", "being"
    );

    public HybridRecommendationService(
            MovieRepository movieRepository,
            RatingRepository ratingRepository,
            UserRepository userRepository) {

        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
        this.userRepository = userRepository;
    }

    public List<PersonalizedRecommendationResponse>
    getPersonalizedRecommendations(String email) {

        // 1. Find logged-in user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Long userId = user.getUserId();

        // 2. Get all movies
        List<Movie> movies = movieRepository.findAll();

        // 3. Get user's ratings
        List<Rating> userRatings =
                ratingRepository.findByUserId(userId);

        if (movies.isEmpty()) {
            return Collections.emptyList();
        }

        if (userRatings.isEmpty()) {
            throw new IllegalStateException(
                    "Please rate at least one movie first"
            );
        }

        // 4. Create a set of already-rated movie IDs
        Set<Long> ratedMovieIds = userRatings.stream()
                .map(Rating::getMovieId)
                .collect(Collectors.toSet());

        // 5. Prepare movie documents
        List<String> documents = movies.stream()
                .map(this::createMovieDocument)
                .toList();

        // 6. Calculate TF-IDF vectors
        List<Map<String, Double>> vectors =
                calculateTfIdf(documents);

        // 7. Create movie ID to vector mapping
        Map<Long, Map<String, Double>> movieVectors =
                new HashMap<>();

        for (int i = 0; i < movies.size(); i++) {
            movieVectors.put(
                    movies.get(i).getMovieId(),
                    vectors.get(i)
            );
        }

        // 8. Calculate average rating for each movie
        Map<Long, Double> averageRatings = new HashMap<>();

        Map<Long, List<Rating>> allRatings =
                ratingRepository.findAll().stream()
                        .collect(Collectors.groupingBy(
                                Rating::getMovieId
                        ));

        for (Map.Entry<Long, List<Rating>> entry
                : allRatings.entrySet()) {

            double average = entry.getValue().stream()
                    .mapToDouble(Rating::getRating)
                    .average()
                    .orElse(0.0);

            averageRatings.put(entry.getKey(), average);
        }

        // 9. Generate recommendations
        List<PersonalizedRecommendationResponse> recommendations =
                new ArrayList<>();

        for (Movie candidate : movies) {

            // Skip movies already rated by the user
            if (ratedMovieIds.contains(candidate.getMovieId())) {
                continue;
            }

            double weightedSimilarity = 0.0;
            double totalWeight = 0.0;

            // Compare candidate with every movie rated by user
            for (Rating rating : userRatings) {

                Map<String, Double> ratedVector =
                        movieVectors.get(rating.getMovieId());

                Map<String, Double> candidateVector =
                        movieVectors.get(candidate.getMovieId());

                if (ratedVector == null || candidateVector == null) {
                    continue;
                }

                double similarity = cosineSimilarity(
                        ratedVector,
                        candidateVector
                );

                // Higher user ratings contribute more
                double preferenceWeight = rating.getRating() / 5.0;

                weightedSimilarity +=
                        similarity * preferenceWeight;

                totalWeight += preferenceWeight;
            }

            double contentScore = totalWeight == 0
                    ? 0.0
                    : weightedSimilarity / totalWeight;

            // 10. Calculate average rating score
            double averageRating = averageRatings.getOrDefault(
                    candidate.getMovieId(), 0.0
            );

            double ratingScore = averageRating / 5.0;

            // 11. Calculate hybrid score
            double hybridScore =
                    (0.80 * contentScore) +
                            (0.20 * ratingScore);

            recommendations.add(
                    new PersonalizedRecommendationResponse(
                            candidate.getMovieId(),
                            candidate.getTitle(),
                            candidate.getGenre(),
                            candidate.getPlot(),
                            candidate.getPoster(),
                            candidate.getImdbRating(),
                            contentScore,
                            averageRating,
                            hybridScore
                    )
            );
        }

        // 12. Sort by highest hybrid score
        recommendations.sort(
                Comparator.comparingDouble(
                        PersonalizedRecommendationResponse::
                                getHybridScore
                ).reversed()
        );

        // 13. Return top 5
        return recommendations.stream()
                .limit(5)
                .collect(Collectors.toList());
    }

    private String createMovieDocument(Movie movie) {

        return String.join(" ",
                safe(movie.getTitle()),
                safe(movie.getGenre()),
                safe(movie.getDirector()),
                safe(movie.getActors()),
                safe(movie.getPlot())
        );
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private List<String> preprocess(String document) {

        return Arrays.stream(
                        document.toLowerCase()
                                .replaceAll("[^a-z0-9\\s]", " ")
                                .split("\\s+")
                )
                .filter(word -> !word.isBlank())
                .filter(word -> !STOP_WORDS.contains(word))
                .collect(Collectors.toList());
    }

    private List<Map<String, Double>> calculateTfIdf(
            List<String> documents) {

        List<List<String>> processedDocuments = documents.stream()
                .map(this::preprocess)
                .toList();

        Map<String, Integer> documentFrequency = new HashMap<>();

        for (List<String> words : processedDocuments) {

            Set<String> uniqueWords = new HashSet<>(words);

            for (String word : uniqueWords) {
                documentFrequency.merge(word, 1, Integer::sum);
            }
        }

        int totalDocuments = processedDocuments.size();

        List<Map<String, Double>> vectors = new ArrayList<>();

        for (List<String> words : processedDocuments) {

            Map<String, Integer> termFrequency = new HashMap<>();

            for (String word : words) {
                termFrequency.merge(word, 1, Integer::sum);
            }

            Map<String, Double> vector = new HashMap<>();

            int totalWords = words.size();

            if (totalWords == 0) {
                vectors.add(vector);
                continue;
            }

            for (Map.Entry<String, Integer> entry
                    : termFrequency.entrySet()) {

                String word = entry.getKey();

                double tf =
                        (double) entry.getValue() / totalWords;

                double idf = Math.log(
                        (double) (totalDocuments + 1) /
                                (documentFrequency.get(word) + 1)
                ) + 1;

                vector.put(word, tf * idf);
            }

            vectors.add(vector);
        }

        return vectors;
    }

    private double cosineSimilarity(
            Map<String, Double> vectorA,
            Map<String, Double> vectorB) {

        double dotProduct = 0.0;
        double magnitudeA = 0.0;
        double magnitudeB = 0.0;

        for (Map.Entry<String, Double> entry
                : vectorA.entrySet()) {

            double valueA = entry.getValue();

            double valueB = vectorB.getOrDefault(
                    entry.getKey(), 0.0
            );

            dotProduct += valueA * valueB;
            magnitudeA += valueA * valueA;
        }

        for (double value : vectorB.values()) {
            magnitudeB += value * value;
        }

        if (magnitudeA == 0 || magnitudeB == 0) {
            return 0.0;
        }

        return dotProduct /
                (Math.sqrt(magnitudeA) * Math.sqrt(magnitudeB));
    }
}