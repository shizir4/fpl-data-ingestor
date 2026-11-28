package com.fpldata.ingestor.ingest.fpl;

import java.net.http.HttpClient;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * HTTP adapter for the FPL public API.
 *
 * Owns transport concerns only: base URL, timeouts, compression, headers.
 * It deliberately returns raw JSON so that parsing lives in the mapper and a
 * failure here can only be a network or upstream problem.
 */
@Component
public class FplApiClient implements BootstrapStaticClient {

    private static final Logger log = LoggerFactory.getLogger(FplApiClient.class);

    private final RestClient http;

    public FplApiClient(
            @Value("${fpl.api.base-url:https://fantasy.premierleague.com}") String baseUrl,
            @Value("${fpl.api.connect-timeout:10s}") Duration connectTimeout,
            @Value("${fpl.api.read-timeout:30s}") Duration readTimeout) {

        HttpClient jdk = HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(jdk);
        factory.setReadTimeout(readTimeout);
        // Sends Accept-Encoding: gzip and transparently decompresses.
        factory.enableCompression(true);

        this.http = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .defaultHeader(HttpHeaders.USER_AGENT, "fpl-data-ingestor/0.1")
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Override
    public String fetchBootstrapStatic() {
        long started = System.nanoTime();

        String body = http.get()
                .uri("/api/bootstrap-static/")
                .retrieve()
                .body(String.class);

        if (body == null || body.isBlank()) {
            throw new IllegalStateException("bootstrap-static returned an empty body");
        }

        log.debug("bootstrap-static: {} chars in {} ms",
                body.length(), Duration.ofNanos(System.nanoTime() - started).toMillis());
        return body;
    }
}
