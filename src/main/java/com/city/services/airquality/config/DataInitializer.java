package com.city.services.airquality.config;

import com.city.services.airquality.model.AirQualityData;
import com.city.services.airquality.repository.AirQualityRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;
import java.util.Arrays;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final AirQualityRepository repository;

    @PostConstruct
    public void initData() {
        initAirQualityData();
    }

    private void initAirQualityData() {
        if (repository.count() == 0) {
            System.out.println("Initialisation des données qualité air...");

            repository.saveAll(Arrays.asList(
                    new AirQualityData(
                            null, "Tunis Centre", "Centre Ville",
                            85, "Bon", 25.5, 45.2, 30.1, 420.0, 48.3, 12.5,
                            LocalDateTime.now(), LocalDateTime.now()
                    ),
                    new AirQualityData(
                            null, "La Marsa", "Côtière",
                            45, "Excellent", 12.3, 28.7, 18.9, 410.0, 32.1, 8.4,
                            LocalDateTime.now(), LocalDateTime.now()
                    ),
                    new AirQualityData(
                            null, "Ben Arous", "Industrielle",
                            120, "Modéré", 35.8, 68.9, 42.5, 450.0, 55.7, 20.3,
                            LocalDateTime.now(), LocalDateTime.now()
                    ),
                    new AirQualityData(
                            null, "Ariana", "Résidentielle",
                            70, "Bon", 18.9, 35.4, 22.8, 425.0, 38.6, 10.2,
                            LocalDateTime.now(), LocalDateTime.now()
                    ),
                    new AirQualityData(
                            null, "La Manouba", "Universitaire",
                            95, "Bon", 28.3, 50.1, 35.7, 435.0, 45.2, 15.8,
                            LocalDateTime.now(), LocalDateTime.now()
                    )
            ));

            System.out.println("Données qualité air initialisées");
        }
    }

}