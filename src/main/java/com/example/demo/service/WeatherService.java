package com.example.demo.service;

import com.example.demo.entity.SearchHistory;
import com.example.demo.repository.SearchHistoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class WeatherService {

    private static final Logger log = LoggerFactory.getLogger(WeatherService.class);

    private final RestClient restClient;
    private final SearchHistoryRepository historyRepo;

    public WeatherService(RestClient restClient, SearchHistoryRepository historyRepo) {
        this.restClient = restClient;
        this.historyRepo = historyRepo;
    }

    public String searchCitiesRaw(String city, boolean indiaOnly) {
        UriComponentsBuilder uri = UriComponentsBuilder
                .fromUriString("https://geocoding-api.open-meteo.com/v1/search")
                .queryParam("name", city.trim())
                .queryParam("count", 8)
                .queryParam("language", "en")
                .queryParam("format", "json");

        if (indiaOnly) {
            uri.queryParam("countryCode", "IN");
        }

        try {
            String json = restClient.get()
                    .uri(uri.build().encode().toUri())
                    .retrieve()
                    .body(String.class);
            return json != null ? json : "{\"results\":[]}";
        } catch (Exception ex) {
            log.error("Open-Meteo geocoding failed for city={}", city, ex);
            throw new RuntimeException("Geocoding failed: " + ex.getMessage(), ex);
        }
    }

    public String getFullForecastRaw(String cityName, double lat, double lon, String userEmail, boolean logSearch) {
        String url = UriComponentsBuilder
                .fromUriString("https://api.open-meteo.com/v1/forecast")
                .queryParam("latitude", lat)
                .queryParam("longitude", lon)
                .queryParam("current", "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,weather_code,cloud_cover,wind_speed_10m,wind_direction_10m,wind_gusts_10m")
                .queryParam("hourly", "temperature_2m,relative_humidity_2m,precipitation_probability,precipitation,weather_code,visibility,wind_speed_10m,wind_gusts_10m")
                .queryParam("daily", "weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,uv_index_max,precipitation_sum,precipitation_probability_max,wind_speed_10m_max,wind_gusts_10m_max,wind_direction_10m_dominant")
                .queryParam("timezone", "auto")
                .queryParam("forecast_days", 7)
                .build()
                .toUriString();

        try {
            String json = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(String.class);

            if (logSearch && cityName != null && !cityName.isBlank() && userEmail != null) {
                historyRepo.save(new SearchHistory(userEmail, cityName, lat, lon));
            }
            return json;
        } catch (Exception ex) {
            log.error("Open-Meteo forecast failed for lat={}, lon={}", lat, lon, ex);
            throw new RuntimeException("Forecast failed: " + ex.getMessage(), ex);
        }
    }
}