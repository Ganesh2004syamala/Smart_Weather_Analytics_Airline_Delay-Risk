package com.example.demo.repository;

import com.example.demo.entity.FavoriteCity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FavoriteCityRepository extends JpaRepository<FavoriteCity, Long> {
    List<FavoriteCity> findByUserEmailOrderByCreatedAtDesc(String userEmail);
    Optional<FavoriteCity> findByUserEmailAndCityNameIgnoreCase(String userEmail, String cityName);
    void deleteByIdAndUserEmail(Long id, String userEmail);
}