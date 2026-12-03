package com.fpldata.ingestor.ingest;

import java.net.http.HttpClient;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class FplApiClient {

    private final RestClient http;

    public FplApiClient(@Value("${fpl.api.base-url}") String baseUrl,
                        @Value("${fpl.api.connect-timeout}") Duration connectTimeout,
                        @Value("${fpl.api.read-timeout}") Duration readTimeout) {

        HttpClient jdk = HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .build();

        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(jdk);
        factory.setReadTimeout(readTimeout);

        this.http = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    public String fetch() {
        return http.get()
                .uri("/api/bootstrap-static/")
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }
}
