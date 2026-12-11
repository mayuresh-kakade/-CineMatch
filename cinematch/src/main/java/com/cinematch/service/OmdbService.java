
package com.cinematch.service;

import com.cinematch.dto.OmdbResponse;
import com.cinematch.dto.OmdbMovie;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Service
public class OmdbService {

    @Value("${omdb.api.key}")
    private String apiKey;

    @Value("${omdb.api.url}")
    private String apiUrl;

    private final RestClient restClient = RestClient.create();

    public OmdbResponse searchMovie(String title) {
        return searchMovie(title, 1);
    }

    public OmdbResponse searchMovie(String title, int page) {

        URI uri = UriComponentsBuilder.fromUriString(apiUrl)
                .queryParam("apikey", apiKey.trim())
                .queryParam("s", title.trim())
                .queryParam("type", "movie")
                .queryParam("page", page)
                .build()
                .encode()
                .toUri();

        return restClient.get()
                .uri(uri)
                .retrieve()
                .body(OmdbResponse.class);
    }

    public OmdbMovie getMovieDetails(String imdbId) {

        URI uri = UriComponentsBuilder.fromUriString(apiUrl)
                .queryParam("apikey", apiKey.trim())
                .queryParam("i", imdbId.trim())
                .queryParam("plot", "full")
                .build()
                .encode()
                .toUri();

        return restClient.get()
                .uri(uri)
                .retrieve()
                .body(OmdbMovie.class);
    }
}
