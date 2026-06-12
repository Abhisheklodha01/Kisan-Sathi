package com.kisansathi.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.kisansathi.config.WeatherProperties;
import com.kisansathi.entity.VillageMaster;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
@Component
public class OpenMeteoClient {

    private final RestTemplate restTemplate;
    private final WeatherProperties properties;

    public OpenMeteoClient(RestTemplate restTemplate, WeatherProperties properties) {
        this.restTemplate = restTemplate;
        this.properties = properties;
    }

    public Optional<OpenMeteoForecast> fetchForecast(VillageMaster village) {
        URI uri = UriComponentsBuilder
                .fromUriString(properties.getOpenMeteoBaseUrl())
                .queryParam("latitude", village.getLatitude())
                .queryParam("longitude", village.getLongitude())
                .queryParam("current", "temperature_2m,relative_humidity_2m,wind_speed_10m,precipitation")
                .queryParam("daily", "weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum,precipitation_probability_max")
                .queryParam("forecast_days", properties.getForecastDays())
                .queryParam("timezone", properties.getTimezone())
                .build()
                .encode()
                .toUri();

        try {
            OpenMeteoForecast forecast = restTemplate.getForObject(uri, OpenMeteoForecast.class);
            if (forecast == null || forecast.getDaily() == null) {
                log.warn("Empty weather response for village id={}", village.getId());
                return Optional.empty();
            }
            return Optional.of(forecast);
        } catch (Exception ex) {
            log.error("Weather fetch failed for village id={}", village.getId(), ex);
            return Optional.empty();
        }
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class OpenMeteoForecast {
        private CurrentWeather current;
        private DailyWeather daily;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CurrentWeather {
        private String time;

        @JsonProperty("temperature_2m")
        private BigDecimal temperature2m;

        @JsonProperty("relative_humidity_2m")
        private Integer relativeHumidity2m;

        @JsonProperty("wind_speed_10m")
        private BigDecimal windSpeed10m;

        private BigDecimal precipitation;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DailyWeather {
        private List<String> time;

        @JsonProperty("weather_code")
        private List<Integer> weatherCode;

        @JsonProperty("temperature_2m_max")
        private List<BigDecimal> temperature2mMax;

        @JsonProperty("temperature_2m_min")
        private List<BigDecimal> temperature2mMin;

        @JsonProperty("precipitation_sum")
        private List<BigDecimal> precipitationSum;

        @JsonProperty("precipitation_probability_max")
        private List<Integer> precipitationProbabilityMax;
    }
}
