package com.example.demo.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "search_history")
public class SearchHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userEmail;
    private String cityName;
    private double latitude;
    private double longitude;
    private LocalDateTime searchedAt = LocalDateTime.now();

    public SearchHistory() {}

    public SearchHistory(String userEmail, String cityName, double latitude, double longitude) {
        this.userEmail = userEmail;
        this.cityName = cityName;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Long getId() { return id; }
    public String getUserEmail() { return userEmail; }
    public String getCityName() { return cityName; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public LocalDateTime getSearchedAt() { return searchedAt; }
}