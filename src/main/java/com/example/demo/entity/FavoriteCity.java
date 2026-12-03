package com.example.demo.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "favorites")
public class FavoriteCity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String userEmail;

    @Column(nullable = false)
    private String cityName;

    private String admin1;
    private String country;
    private double latitude;
    private double longitude;
    private LocalDateTime createdAt = LocalDateTime.now();

    public FavoriteCity() {}

    public FavoriteCity(String userEmail, String cityName, String admin1, String country, double latitude, double longitude) {
        this.userEmail = userEmail;
        this.cityName = cityName;
        this.admin1 = admin1;
        this.country = country;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Long getId() { return id; }
    public String getUserEmail() { return userEmail; }
    public String getCityName() { return cityName; }
    public String getAdmin1() { return admin1; }
    public String getCountry() { return country; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}