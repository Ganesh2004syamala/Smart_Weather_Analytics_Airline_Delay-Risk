package com.example.demo.controller;

import com.example.demo.entity.FavoriteCity;
import com.example.demo.entity.SearchHistory;
import com.example.demo.repository.FavoriteCityRepository;
import com.example.demo.repository.SearchHistoryRepository;
import com.example.demo.service.WeatherService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class WeatherApiController {

    private final WeatherService weatherService;
    private final SearchHistoryRepository historyRepo;
    private final FavoriteCityRepository favoriteRepo;

    public WeatherApiController(
            WeatherService weatherService,
            SearchHistoryRepository historyRepo,
            FavoriteCityRepository favoriteRepo) {
        this.weatherService = weatherService;
        this.historyRepo = historyRepo;
        this.favoriteRepo = favoriteRepo;
    }

    @GetMapping(value = "/locations", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> searchLocations(
            @RequestParam String city,
            @RequestParam(defaultValue = "false") boolean indiaOnly) {
        try {
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(weatherService.searchCitiesRaw(city, indiaOnly));
        } catch (Exception ex) {
            return ResponseEntity.status(502)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"error\":\"Could not reach Open-Meteo Geocoding API.\"}");
        }
    }

    @GetMapping(value = "/weather/forecast", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getForecast(
            @RequestParam(required = false) String city,
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "true") boolean logSearch,
            Principal principal) {
        try {
            String email = principal != null ? principal.getName() : null;
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(weatherService.getFullForecastRaw(city, lat, lon, email, logSearch));
        } catch (Exception ex) {
            return ResponseEntity.status(502)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"error\":\"Could not reach Open-Meteo Forecast API.\"}");
        }
    }

    @GetMapping("/history")
    public List<SearchHistory> getRecentHistory(Principal principal) {
        return historyRepo.findTop25ByUserEmailOrderBySearchedAtDesc(principal.getName());
    }

    @GetMapping("/favorites")
    public List<FavoriteCity> getFavorites(Principal principal) {
        return favoriteRepo.findByUserEmailOrderByCreatedAtDesc(principal.getName());
    }

    @PostMapping("/favorites")
    public FavoriteCity addFavorite(@RequestBody Map<String, Object> body, Principal principal) {
        String email = principal.getName();
        String cityName = String.valueOf(body.get("cityName"));
        String admin1 = body.get("admin1") != null ? String.valueOf(body.get("admin1")) : "";
        String country = body.get("country") != null ? String.valueOf(body.get("country")) : "";
        double lat = ((Number) body.get("latitude")).doubleValue();
        double lon = ((Number) body.get("longitude")).doubleValue();

        return favoriteRepo.findByUserEmailAndCityNameIgnoreCase(email, cityName)
                .orElseGet(() -> favoriteRepo.save(
                        new FavoriteCity(email, cityName, admin1, country, lat, lon)));
    }

    @DeleteMapping("/favorites/{id}")
    @Transactional
    public ResponseEntity<Void> removeFavorite(@PathVariable Long id, Principal principal) {
        favoriteRepo.deleteByIdAndUserEmail(id, principal.getName());
        return ResponseEntity.noContent().build();
    }
}