package com.city.services.airquality.repository;

import com.city.services.airquality.model.AirQualityData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AirQualityRepository extends MongoRepository<AirQualityData, String> {

    // Méthode 1: Trouver par zone exacte (case sensitive)
    Optional<AirQualityData> findByZone(String zone);

    // Méthode 2: Trouver par zone ET district exacts
    Optional<AirQualityData> findByZoneAndDistrict(String zone, String district);

    // Méthode 3: Trouver toutes les données d'une zone
    List<AirQualityData> findAllByZone(String zone);

    // Méthode 4: Trouver par catégorie AQI
    List<AirQualityData> findByAqiCategory(String category);

    // Méthode 5: Trouver avec AQI supérieur à
    List<AirQualityData> findByAqiGreaterThan(Integer aqi);

    // Méthode 6: Trouver avec AQI inférieur à
    List<AirQualityData> findByAqiLessThan(Integer aqi);
}