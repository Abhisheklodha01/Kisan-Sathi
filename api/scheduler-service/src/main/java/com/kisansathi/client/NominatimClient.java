package com.kisansathi.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.kisansathi.config.GeocodingProperties;
import com.kisansathi.entity.VillageMaster;
import com.kisansathi.util.NominatimRateLimiter;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
@Component
public class NominatimClient {

    private final RestTemplate restTemplate;
    private final GeocodingProperties properties;
    private final NominatimRateLimiter rateLimiter;

    public NominatimClient(
            RestTemplate restTemplate,
            GeocodingProperties properties,
            NominatimRateLimiter rateLimiter) {
        this.restTemplate = restTemplate;
        this.properties = properties;
        this.rateLimiter = rateLimiter;
    }

    public Optional<Coordinates> geocode(VillageMaster village) {
        List<String> queries = List.of(
                String.join(", ",
                        village.getVillageName(),
                        village.getTaluka(),
                        village.getDistrict(),
                        village.getState(),
                        "India"),
                String.join(", ",
                        village.getVillageName(),
                        village.getDistrict(),
                        village.getState(),
                        "India"));

        for (String query : queries) {
            Optional<Coordinates> coordinates = geocodeQueryWithRetry(village.getId(), query);
            if (coordinates.isPresent()) {
                return coordinates;
            }
        }
        return Optional.empty();
    }

    private Optional<Coordinates> geocodeQueryWithRetry(Long villageId, String query) {
        int attempts = 0;
        long backoffMs = properties.getRateLimitBackoffMs();

        while (attempts <= properties.getMaxRetries()) {
            try {
                return geocodeQuery(villageId, query);
            } catch (RateLimitedException ex) {
                attempts++;
                if (attempts > properties.getMaxRetries()) {
                    log.warn(
                            "Nominatim rate limited for village id={} after {} retries",
                            villageId,
                            properties.getMaxRetries());
                    return Optional.empty();
                }
                log.warn(
                        "Nominatim rate limited for village id={}, retry {}/{} in {}ms",
                        villageId,
                        attempts,
                        properties.getMaxRetries(),
                        backoffMs);
                sleep(backoffMs);
                backoffMs *= 2;
            }
        }
        return Optional.empty();
    }

    private Optional<Coordinates> geocodeQuery(Long villageId, String query) {
        rateLimiter.acquire();

        URI uri = UriComponentsBuilder
                .fromUriString(properties.getNominatimBaseUrl())
                .queryParam("format", "json")
                .queryParam("limit", 1)
                .queryParam("q", query)
                .build()
                .encode()
                .toUri();

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.USER_AGENT, properties.getUserAgent());
        HttpEntity<Void> request = new HttpEntity<>(headers);

        try {
            ResponseEntity<NominatimResult[]> response = restTemplate.exchange(
                    uri, HttpMethod.GET, request, NominatimResult[].class);

            NominatimResult[] results = response.getBody();
            if (results == null || results.length == 0) {
                log.warn("No geocoding result for village id={} query={}", villageId, query);
                return Optional.empty();
            }

            NominatimResult result = results[0];
            return Optional.of(new Coordinates(
                    new BigDecimal(result.getLat()),
                    new BigDecimal(result.getLon())));
        } catch (HttpClientErrorException.TooManyRequests ex) {
            throw new RateLimitedException(ex);
        } catch (Exception ex) {
            log.error("Geocoding failed for village id={} query={}", villageId, query, ex);
            return Optional.empty();
        }
    }

    private void sleep(long delayMs) {
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Geocoding interrupted", ex);
        }
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class NominatimResult {
        private String lat;
        private String lon;
    }

    public static final class Coordinates {

        private final BigDecimal latitude;
        private final BigDecimal longitude;

        public Coordinates(BigDecimal latitude, BigDecimal longitude) {
            this.latitude = latitude;
            this.longitude = longitude;
        }

        public BigDecimal latitude() {
            return latitude;
        }

        public BigDecimal longitude() {
            return longitude;
        }
    }

    private static final class RateLimitedException extends RuntimeException {
        private RateLimitedException(Throwable cause) {
            super(cause);
        }
    }
}
