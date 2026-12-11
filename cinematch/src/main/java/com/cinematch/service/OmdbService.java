package com.cinematch.service;

import com.cinematch.dto.OmdbResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class OmdbService {

    @Value("${omdb.api.key}")
    private String apiKey;

    @Value("${omdb.api.url}")
    private String apiUrl;

    private final RestClient restClient = RestClient.create();

    public OmdbResponse searchMovie(String title) {

        String url = UriComponentsBuilder
                .fromUriString(apiUrl)
                .queryParam("apikey", apiKey)
                .queryParam("t", title)
                .build()
                .encode()
                .toUriString();

        return restClient.get()
                .uri(url)
                .retrieve()
                .body(OmdbResponse.class);
    }
}