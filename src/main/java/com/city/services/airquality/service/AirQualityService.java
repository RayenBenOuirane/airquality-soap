package com.city.services.airquality.service;

import com.city.services.airquality.model.AirQualityData;
import com.city.services.airquality.repository.AirQualityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AirQualityService {

    private final AirQualityRepository repository;

    public AirQualityData getCurrentAirQuality(String zone, String district) {
        log.info("Recherche qualité air - Zone: '{}', District: '{}'", zone, district);

        // Nettoyer les inputs
        String cleanedZone = cleanInput(zone);
        String cleanedDistrict = cleanInput(district);

        Optional<AirQualityData> result;

        // 1. Si district est spécifié, chercher zone+district
        if (cleanedDistrict != null && !cleanedDistrict.isEmpty()) {
            log.info("Recherche par zone '{}' et district '{}'", cleanedZone, cleanedDistrict);

            // Essayer d'abord la correspondance exacte
            result = repository.findByZoneAndDistrict(cleanedZone, cleanedDistrict);

            // Si pas trouvé, essayer sans tenir compte de la casse
            if (result.isEmpty()) {
                result = findByZoneAndDistrictIgnoreCase(cleanedZone, cleanedDistrict);
            }

        } else {
            // 2. Si seulement zone est spécifié
            log.info("Recherche par zone seulement: '{}'", cleanedZone);

            // Essayer d'abord la correspondance exacte
            result = repository.findByZone(cleanedZone);

            // Si pas trouvé, essayer sans tenir compte de la casse
            if (result.isEmpty()) {
                result = findByZoneIgnoreCase(cleanedZone);
            }
        }

        // 3. Retourner le résultat ou lever une exception
        if (result.isPresent()) {
            AirQualityData data = result.get();
            log.info("Données trouvées: {} (AQI: {})", data.getZone(), data.getAqi());
            return data;
        } else {
            log.error("Aucune donnée trouvée pour zone: '{}'", cleanedZone);
            throw new RuntimeException("Aucune donnée de qualité d'air trouvée pour: " + cleanedZone);
        }
    }

    // Méthode helper pour recherche case-insensitive
    private Optional<AirQualityData> findByZoneIgnoreCase(String zone) {
        return repository.findAll().stream()
                .filter(data -> data.getZone() != null
                        && data.getZone().equalsIgnoreCase(zone))
                .findFirst();
    }

    // Méthode helper pour recherche zone+district case-insensitive
    private Optional<AirQualityData> findByZoneAndDistrictIgnoreCase(String zone, String district) {
        return repository.findAll().stream()
                .filter(data -> data.getZone() != null && data.getDistrict() != null
                        && data.getZone().equalsIgnoreCase(zone)
                        && data.getDistrict().equalsIgnoreCase(district))
                .findFirst();
    }

    // Nettoyer l'input
    private String cleanInput(String input) {
        if (input == null) return null;
        return input.trim();
    }

    // Méthodes supplémentaires utiles
    public List<AirQualityData> getAllData() {
        return repository.findAll();
    }

    public List<AirQualityData> getByZone(String zone) {
        return repository.findAllByZone(zone);
    }

    public List<AirQualityData> getByCategory(String category) {
        return repository.findByAqiCategory(category);
    }

    public long getTotalRecords() {
        return repository.count();
    }

    // Log le contenu de la base (pour debug)
    public void logDatabaseContent() {
        long count = repository.count();
        log.info("MongoDB - Total enregistrements: {}", count);

        if (count > 0) {
            log.info("Contenu de la base:");
            repository.findAll().forEach(data -> {
                log.info("   - {} | {} | AQI: {} | Cat: {}",
                        data.getZone(),
                        data.getDistrict(),
                        data.getAqi(),
                        data.getAqiCategory());
            });
        }
    }
}