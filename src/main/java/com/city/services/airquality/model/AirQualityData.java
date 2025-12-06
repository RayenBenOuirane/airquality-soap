package com.city.services.airquality.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "air_quality_data")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AirQualityData {

    @Id
    private String id;

    private String zone;
    private String district;

    private Integer aqi;
    private String aqiCategory;

    private Double pm25;
    private Double pm10;
    private Double no2;
    private Double co2;
    private Double o3;
    private Double so2;

    private LocalDateTime measurementTime;
    private LocalDateTime lastUpdate;
}