package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class WeatherDtos {

    public record GeocodingResponse(List<LocationItem> results) {}

    public record LocationItem(
        String name,
        String admin1,
        String country,
        Double latitude,
        Double longitude,
        String timezone
    ) {}

    public record ForecastResponse(
        String timezone,
        CurrentData current,
        DailyData daily
    ) {}

    public record CurrentData(
        String time,
        @JsonProperty("temperature_2m") Double temperature,
        @JsonProperty("relative_humidity_2m") Integer humidity,
        @JsonProperty("apparent_temperature") Double feelsLike,
        @JsonProperty("wind_speed_10m") Double windSpeed,
        @JsonProperty("weather_code") Integer weatherCode
    ) {}

    public record DailyData(
        List<String> time,
        @JsonProperty("temperature_2m_max") List<Double> maxTemp,
        @JsonProperty("temperature_2m_min") List<Double> minTemp,
        @JsonProperty("precipitation_probability_max") List<Integer> rainProb
    ) {}

    public record DashboardDto(
        String city,
        CurrentData current,
        DailyData daily,
        double avgMaxTemp,
        int highestRainChance,
        List<String> advisories,
        List<String> activities
    ) {}
}