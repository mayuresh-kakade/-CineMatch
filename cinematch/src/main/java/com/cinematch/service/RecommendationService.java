
        package com.cinematch.service;

import com.cinematch.dto.RecommendationResponse;
import com.cinematch.entity.Movie;
import com.cinematch.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private final MovieRepository movieRepository;

    public RecommendationService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    // Common English words that do not provide useful movie information
    private static final Set<String> STOP_WORDS = Set.of(
            "the", "is", "and", "a", "an", "of", "in",
            "to", "for", "on", "with", "by", "at",
            "from", "as", "it", "its", "this", "that",
            "he", "she", "they", "we", "you", "are",
            "was", "were", "be", "been", "being",
            "has", "have", "had", "do", "does", "did"
    );

    public List<RecommendationResponse> getRecommendations(Long movieId) {

        // 1. Find selected movie
        Movie selectedMovie = movieRepository.findById(movieId)
                .orElseThrow(() -> new RuntimeException("Movie not found"));

        // 2. Get all movies
        List<Movie> movies = movieRepository.findAll();

        // 3. Remove selected movie from recommendation candidates
        List<Movie> otherMovies = movies.stream()
                .filter(movie -> !movie.getMovieId().equals(movieId))
                .collect(Collectors.toList());

        if (otherMovies.isEmpty()) {
            return Collections.emptyList();
        }

        // 4. Create text documents
        List<String> documents = new ArrayList<>();

        documents.add(createMovieDocument(selectedMovie));

        for (Movie movie : otherMovies) {
            documents.add(createMovieDocument(movie));
        }

        // 5. Calculate TF-IDF vectors
        List<Map<String, Double>> tfidfVectors =
                calculateTfIdf(documents);

        Map<String, Double> selectedVector = tfidfVectors.get(0);

        // 6. Calculate similarity for every other movie
        List<RecommendationResponse> recommendations =
                new ArrayList<>();

        for (int i = 0; i < otherMovies.size(); i++) {

            Movie movie = otherMovies.get(i);

            Map<String, Double> movieVector =
                    tfidfVectors.get(i + 1);

            double similarity = cosineSimilarity(
                    selectedVector,
                    movieVector
            );

            recommendations.add(new RecommendationResponse(
                    movie.getMovieId(),
                    movie.getTitle(),
                    movie.getGenre(),
                    movie.getPlot(),
                    movie.getPoster(),
                    movie.getImdbRating(),
                    similarity
            ));
        }

        // 7. Sort by highest similarity
        recommendations.sort(
                Comparator.comparingDouble(
                        RecommendationResponse::getSimilarityScore
                ).reversed()
        );

        // 8. Return top 5
        return recommendations.stream()
                .limit(5)
                .collect(Collectors.toList());
    }

    // Combine movie information into one document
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

    // Text preprocessing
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

    // TF-IDF calculation
    private List<Map<String, Double>> calculateTfIdf(
            List<String> documents) {

        List<List<String>> processedDocuments = documents.stream()
                .map(this::preprocess)
                .collect(Collectors.toList());

        Map<String, Integer> documentFrequency = new HashMap<>();

        // Calculate document frequency
        for (List<String> words : processedDocuments) {

            Set<String> uniqueWords = new HashSet<>(words);

            for (String word : uniqueWords) {
                documentFrequency.merge(word, 1, Integer::sum);
            }
        }

        int totalDocuments = processedDocuments.size();

        List<Map<String, Double>> vectors = new ArrayList<>();

        // Calculate TF-IDF for each document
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

                double tf = (double) entry.getValue() / totalWords;

                double idf = Math.log(
                        (double) (totalDocuments + 1) /
                                (documentFrequency.get(word) + 1)
                ) + 1;

                double tfidf = tf * idf;

                vector.put(word, tfidf);
            }

            vectors.add(vector);
        }

        return vectors;
    }

    // Cosine Similarity calculation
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
