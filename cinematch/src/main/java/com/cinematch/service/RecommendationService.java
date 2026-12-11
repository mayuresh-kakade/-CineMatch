
package com.cinematch.service;

import com.cinematch.dto.RecommendationResponse;
import com.cinematch.entity.Movie;
import com.cinematch.entity.MovieLike;
import com.cinematch.repository.MovieLikeRepository;
import com.cinematch.repository.MovieRepository;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private final MovieRepository movieRepository;
    private final MovieLikeRepository movieLikeRepository;

    public RecommendationService(
            MovieRepository movieRepository,
            MovieLikeRepository movieLikeRepository) {

        this.movieRepository = movieRepository;
        this.movieLikeRepository = movieLikeRepository;
    }

    private static final Set<String> STOP_WORDS = Set.of(
            "the", "is", "and", "a", "an", "of", "in",
            "to", "for", "on", "with", "by", "at",
            "from", "as", "it", "its", "this", "that",
            "he", "she", "they", "we", "you", "are",
            "was", "were", "be", "been", "being",
            "has", "have", "had", "do", "does", "did"
    );

    // Recommendations for a selected movie
    public List<RecommendationResponse> getRecommendations(Long movieId) {

        Movie selectedMovie = movieRepository.findById(movieId)
                .orElseThrow(() -> new RuntimeException("Movie not found"));

        List<Movie> allMovies = movieRepository.findAll();

        List<String> documents = allMovies.stream()
                .map(this::createMovieDocument)
                .collect(Collectors.toList());

        List<Map<String, Double>> vectors = calculateTfIdf(documents);

        int selectedIndex = -1;

        for (int i = 0; i < allMovies.size(); i++) {
            if (allMovies.get(i).getMovieId().equals(movieId)) {
                selectedIndex = i;
                break;
            }
        }

        if (selectedIndex == -1) {
            return Collections.emptyList();
        }

        Map<String, Double> selectedVector = vectors.get(selectedIndex);

        Set<Long> excludedIds = new HashSet<>();
        excludedIds.add(movieId);

        return generateRecommendations(
                allMovies,
                Collections.singletonList(selectedMovie),
                excludedIds,
                selectedVector
        );
    }

    // Personalized recommendations based on liked movies
    public List<RecommendationResponse> getRecommendationsForUser(
            Long userId) {

        List<MovieLike> likes =
                movieLikeRepository.findByUserUserId(userId);

        if (likes.isEmpty()) {
            return Collections.emptyList();
        }

        List<Movie> likedMovies = likes.stream()
                .map(MovieLike::getMovie)
                .collect(Collectors.toList());

        Set<Long> likedMovieIds = likedMovies.stream()
                .map(Movie::getMovieId)
                .collect(Collectors.toSet());

        List<Movie> allMovies = movieRepository.findAll();

        List<String> documents = allMovies.stream()
                .map(this::createMovieDocument)
                .collect(Collectors.toList());

        List<Map<String, Double>> vectors = calculateTfIdf(documents);

        Map<String, Double> userProfile = new HashMap<>();

        // Build user profile from liked movies
        for (Movie likedMovie : likedMovies) {

            for (int i = 0; i < allMovies.size(); i++) {

                if (allMovies.get(i).getMovieId()
                        .equals(likedMovie.getMovieId())) {

                    Map<String, Double> likedVector = vectors.get(i);

                    for (Map.Entry<String, Double> entry
                            : likedVector.entrySet()) {

                        userProfile.merge(
                                entry.getKey(),
                                entry.getValue(),
                                Double::sum
                        );
                    }

                    break;
                }
            }
        }

        // Average the liked movie vectors
        for (Map.Entry<String, Double> entry
                : userProfile.entrySet()) {

            entry.setValue(entry.getValue() / likedMovies.size());
        }

        return generateRecommendations(
                allMovies,
                likedMovies,
                likedMovieIds,
                userProfile
        );
    }

    // Main recommendation logic
    private List<RecommendationResponse> generateRecommendations(
            List<Movie> allMovies,
            List<Movie> likedMovies,
            Set<Long> excludedIds,
            Map<String, Double> userProfile) {

        List<RecommendationResponse> franchiseMovies =
                new ArrayList<>();

        List<RecommendationResponse> similarMovies =
                new ArrayList<>();

        for (int i = 0; i < allMovies.size(); i++) {

            Movie movie = allMovies.get(i);

            if (excludedIds.contains(movie.getMovieId())) {
                continue;
            }

            double similarity = cosineSimilarity(
                    userProfile,
                    calculateMovieVector(movie, allMovies, i)
            );

            boolean sameFranchise =
                    belongsToLikedFranchise(movie, likedMovies);

            double finalScore = similarity;

            if (sameFranchise) {
                // Strong priority for all movies in the same franchise
                finalScore += 2.0;
            } else {
                finalScore += calculateRelationshipBoost(
                        movie,
                        likedMovies
                );
            }

            RecommendationResponse response =
                    new RecommendationResponse(
                            movie.getMovieId(),
                            movie.getTitle(),
                            movie.getGenre(),
                            movie.getPlot(),
                            movie.getPoster(),
                            movie.getImdbRating(),
                            finalScore
                    );

            if (sameFranchise) {
                franchiseMovies.add(response);
            } else {
                similarMovies.add(response);
            }
        }

        Comparator<RecommendationResponse> comparator =
                Comparator.comparingDouble(
                        RecommendationResponse::getSimilarityScore
                ).reversed();

        franchiseMovies.sort(comparator);
        similarMovies.sort(comparator);

        // Include every available movie from the liked franchises
        List<RecommendationResponse> recommendations =
                new ArrayList<>(franchiseMovies);

        // Fill remaining slots with similar movies
        for (RecommendationResponse movie : similarMovies) {

            if (recommendations.size() >= 5) {
                break;
            }

            recommendations.add(movie);
        }

        return recommendations;
    }

    // Find whether a movie belongs to any liked movie's franchise
    private boolean belongsToLikedFranchise(
            Movie candidate,
            List<Movie> likedMovies) {

        String candidateFranchise = candidate.getFranchise();

        if (candidateFranchise == null ||
                candidateFranchise.isBlank()) {
            return false;
        }

        for (Movie likedMovie : likedMovies) {

            String likedFranchise = likedMovie.getFranchise();

            if (likedFranchise != null &&
                    !likedFranchise.isBlank() &&
                    candidateFranchise.trim()
                            .equalsIgnoreCase(likedFranchise.trim())) {

                return true;
            }
        }

        return false;
    }

    // Get the TF-IDF vector for one movie
    private Map<String, Double> calculateMovieVector(
            Movie movie,
            List<Movie> allMovies,
            int index) {

        List<String> documents = allMovies.stream()
                .map(this::createMovieDocument)
                .collect(Collectors.toList());

        List<Map<String, Double>> vectors = calculateTfIdf(documents);

        return vectors.get(index);
    }

    // Additional score for related movies
    private double calculateRelationshipBoost(
            Movie candidate,
            List<Movie> likedMovies) {

        double maximumBoost = 0.0;

        for (Movie likedMovie : likedMovies) {

            double titleSimilarity = calculateTitleSimilarity(
                    candidate.getTitle(),
                    likedMovie.getTitle()
            );

            boolean sameDirector = sameText(
                    candidate.getDirector(),
                    likedMovie.getDirector()
            );

            double actorSimilarity = calculateActorSimilarity(
                    candidate.getActors(),
                    likedMovie.getActors()
            );

            double boost = 0.0;

            if (titleSimilarity >= 0.5) {
                boost += 0.50 * titleSimilarity;

                if (sameDirector) {
                    boost += 0.25;
                }
            } else {

                if (sameDirector) {
                    boost += 0.10;
                }

                boost += 0.10 * actorSimilarity;
            }

            maximumBoost = Math.max(maximumBoost, boost);
        }

        return maximumBoost;
    }

    // Compare meaningful words in movie titles
    private double calculateTitleSimilarity(
            String title1,
            String title2) {

        Set<String> words1 = getTitleWords(title1);
        Set<String> words2 = getTitleWords(title2);

        if (words1.isEmpty() || words2.isEmpty()) {
            return 0.0;
        }

        Set<String> commonWords = new HashSet<>(words1);
        commonWords.retainAll(words2);

        Set<String> allWords = new HashSet<>(words1);
        allWords.addAll(words2);

        return (double) commonWords.size() / allWords.size();
    }

    private Set<String> getTitleWords(String title) {

        if (title == null || title.isBlank()) {
            return Collections.emptySet();
        }

        return Arrays.stream(
                        title.toLowerCase()
                                .replaceAll("[^a-z0-9\\s]", " ")
                                .split("\\s+")
                )
                .filter(word -> !word.isBlank())
                .filter(word -> !STOP_WORDS.contains(word))
                .collect(Collectors.toSet());
    }

    // Check director names
    private boolean sameText(String value1, String value2) {

        if (value1 == null || value2 == null) {
            return false;
        }

        if (value1.isBlank() || value2.isBlank()) {
            return false;
        }

        return value1.trim().equalsIgnoreCase(value2.trim());
    }

    // Compare actors
    private double calculateActorSimilarity(
            String actors1,
            String actors2) {

        if (actors1 == null || actors2 == null) {
            return 0.0;
        }

        Set<String> set1 = Arrays.stream(actors1.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toSet());

        Set<String> set2 = Arrays.stream(actors2.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toSet());

        if (set1.isEmpty() || set2.isEmpty()) {
            return 0.0;
        }

        Set<String> common = new HashSet<>(set1);
        common.retainAll(set2);

        Set<String> all = new HashSet<>(set1);
        all.addAll(set2);

        return (double) common.size() / all.size();
    }

    // Combine movie information
    private String createMovieDocument(Movie movie) {

        return String.join(" ",
                safe(movie.getTitle()),
                safe(movie.getGenre()),
                safe(movie.getDirector()),
                safe(movie.getActors()),
                safe(movie.getPlot()),
                safe(movie.getFranchise())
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

                double tf = (double) entry.getValue() / totalWords;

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

    // Cosine similarity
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
