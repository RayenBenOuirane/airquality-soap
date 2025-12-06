package com.city.services.airquality.endpoint;

import com.city.services.airquality.model.AirQualityData;
import com.city.services.airquality.service.AirQualityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Endpoint
public class AirQualityEndpoint {

    private static final String NAMESPACE_URI = "http://cityservices.com/airquality";

    private final AirQualityService airQualityService;
    private static final Map<String, Double> POLLUTANT_LIMITS = Map.of(
            "pm25", 25.0,   // µg/m³ (moyenne annuelle OMS)
            "pm10", 50.0,   // µg/m³ (moyenne annuelle OMS)
            "no2", 40.0,    // µg/m³ (moyenne annuelle OMS)
            "o3", 100.0,    // µg/m³ (moyenne sur 8h OMS)
            "so2", 40.0     // µg/m³ (moyenne sur 24h OMS)
    );
    @Autowired
    public AirQualityEndpoint(AirQualityService airQualityService) {
        this.airQualityService = airQualityService;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "GetAirQualityRequest")
    @ResponsePayload
    public Element getAirQuality(@RequestPayload Element requestElement) throws Exception {

        System.out.println("SOAP Request reçu: GetAirQuality avec polluants");

        // Extraire les paramètres
        String zone = extractValue(requestElement, "zone");
        String district = extractValue(requestElement, "district");
        boolean includePollutants = extractBooleanValue(requestElement, "includePollutants", true);

        System.out.println(" Paramètres - Zone: " + zone + ", District: " + district + ", Polluants: " + includePollutants);

        try {
            // Récupérer les données depuis MongoDB
            AirQualityData data = airQualityService.getCurrentAirQuality(zone, district);

            System.out.println("Données récupérées depuis MongoDB: " + data.getZone());

            // Créer la réponse XML avec polluants
            return createGetAirQualityResponse(data, includePollutants);

        } catch (Exception e) {
            System.err.println("Erreur: " + e.getMessage());
            return createErrorResponse(e.getMessage());
        }
    }

    private Element createGetAirQualityResponse(AirQualityData data, boolean includePollutants) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.newDocument();

        Element response = document.createElementNS(NAMESPACE_URI, "GetAirQualityResponse");

        // Informations de base
        addElement(document, response, "zone", data.getZone());
        addElement(document, response, "district", data.getDistrict());
        addElement(document, response, "aqi", String.valueOf(data.getAqi()));
        addElement(document, response, "aqiCategory", data.getAqiCategory());

        // Section des polluants
        if (includePollutants && dataHasPollutants(data)) {
            Element pollutantsElement = document.createElementNS(NAMESPACE_URI, "pollutants");
            response.appendChild(pollutantsElement);

            addElement(document, pollutantsElement, "pm25", formatDouble(data.getPm25()));
            addElement(document, pollutantsElement, "pm10", formatDouble(data.getPm10()));
            addElement(document, pollutantsElement, "no2", formatDouble(data.getNo2()));
            addElement(document, pollutantsElement, "co2", formatDouble(data.getCo2()));
            addElement(document, pollutantsElement, "o3", formatDouble(data.getO3()));
            addElement(document, pollutantsElement, "so2", formatDouble(data.getSo2()));

            // Polluant principal
            String mainPollutant = getMainPollutant(data);
            addElement(document, pollutantsElement, "mainPollutant", mainPollutant);

            // Niveau de pollution basé sur les polluants
            String pollutionLevel = getPollutionLevel(data);
            addElement(document, pollutantsElement, "pollutionLevel", pollutionLevel);

            // Conseil spécifique à la pollution
            String pollutionAdvice = getPollutionAdvice(data);
            addElement(document, response, "pollutionAdvice", pollutionAdvice);
        }

        // Timestamp et conseil santé
        addElement(document, response, "measurementTime",
                data.getMeasurementTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        addElement(document, response, "healthAdvice", getHealthAdvice(data.getAqi()));

        return response;
    }

    private boolean dataHasPollutants(AirQualityData data) {
        return data.getPm25() != null && data.getPm10() != null &&
                data.getNo2() != null && data.getCo2() != null &&
                data.getO3() != null && data.getSo2() != null;
    }

    private String getMainPollutant(AirQualityData data) {
        Map<String, Double> pollutants = new HashMap<>();
        pollutants.put("PM2.5", data.getPm25());
        pollutants.put("PM10", data.getPm10());
        pollutants.put("NO₂", data.getNo2());
        pollutants.put("O₃", data.getO3());
        pollutants.put("SO₂", data.getSo2());

        return pollutants.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");
    }

    private String getPollutionLevel(AirQualityData data) {
        // Déterminer le niveau basé sur le polluant le plus élevé
        double maxPollutant = Math.max(
                Math.max(data.getPm25(), data.getPm10()),
                Math.max(data.getNo2(), data.getO3())
        );

        if (maxPollutant <= 25) return "Faible";
        if (maxPollutant <= 50) return "Modérée";
        if (maxPollutant <= 100) return "Élevée";
        if (maxPollutant <= 200) return "Très élevée";
        return "Dangereuse";
    }

    private String getPollutionAdvice(AirQualityData data) {
        StringBuilder advice = new StringBuilder();

        // Conseils spécifiques par polluant
        if (data.getPm25() > 25) {
            advice.append("PM2.5 élevé: Portez un masque si sensible. ");
        }
        if (data.getNo2() > 40) {
            advice.append("NO₂ élevé: Évitez les zones de trafic dense. ");
        }
        if (data.getO3() > 100) {
            advice.append("O₃ élevé: Limitez les activités extérieures l'après-midi. ");
        }
        if (data.getSo2() > 40) {
            advice.append("SO₂ élevé: Personnes asthmatiques, prenez des précautions. ");
        }

        if (advice.length() == 0) {
            advice.append("Pollution dans les normes. Activités normales.");
        }

        return advice.toString();
    }

    private double getSafeLimit(String pollutant) {
        return POLLUTANT_LIMITS.getOrDefault(
                pollutant.toLowerCase().replace("₂", "2").replace("₃", "3").replace("₂", "2"),
                0.0
        );
    }

    private String formatDouble(Double value) {
        return value != null ? String.format("%.2f", value) : "0.00";
    }

    private String extractValue(Element parent, String tagName) {
        Node node = parent.getElementsByTagNameNS(NAMESPACE_URI, tagName).item(0);
        return node != null ? node.getTextContent().trim() : null;
    }

    private boolean extractBooleanValue(Element parent, String tagName, boolean defaultValue) {
        String value = extractValue(parent, tagName);
        if (value == null) return defaultValue;
        return Boolean.parseBoolean(value);
    }

    private void addElement(Document doc, Element parent, String name, String value) {
        if (value != null) {
            Element element = doc.createElementNS(NAMESPACE_URI, name);
            element.setTextContent(value);
            parent.appendChild(element);
        }
    }

    private String getHealthAdvice(int aqi) {
        if (aqi <= 50) return "Air excellent. Activités normales.";
        if (aqi <= 100) return "Air acceptable. Personnes sensibles, limiter efforts.";
        if (aqi <= 150) return "Air modéré. Limiter activités prolongées.";
        if (aqi <= 200) return "Air mauvais. Éviter activités extérieures.";
        if (aqi <= 300) return "Air très mauvais. Rester à l'intérieur.";
        return "Air dangereux. Éviter toute exposition.";
    }
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "CompareAirQualityRequest")
    @ResponsePayload
    public Element compareAirQuality(@RequestPayload Element requestElement) throws Exception {

        System.out.println("🔵 SOAP Request reçu: CompareAirQuality");

        String zone1 = extractValue(requestElement, "zone1");
        String zone2 = extractValue(requestElement, "zone2");

        System.out.println("🔵 Comparaison - Zone1: " + zone1 + ", Zone2: " + zone2);

        try {
            // Récupérer les deux jeux de données
            AirQualityData data1 = airQualityService.getCurrentAirQuality(zone1, null);
            AirQualityData data2 = airQualityService.getCurrentAirQuality(zone2, null);

            // Créer la réponse
            return createCompareAirQualityResponse(data1, data2);

        } catch (Exception e) {
            System.err.println("Erreur: " + e.getMessage());
            return createErrorResponse(e.getMessage());
        }
    }

    private Element createCompareAirQualityResponse(AirQualityData data1, AirQualityData data2) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.newDocument();

        Element response = document.createElementNS(NAMESPACE_URI, "CompareAirQualityResponse");
        Element comparison = document.createElement("comparisonResult");
        response.appendChild(comparison);

        // Zone 1
        Element zone1Data = document.createElement("zone1Data");
        addElement(document, zone1Data, "zone", data1.getZone());
        addElement(document, zone1Data, "aqi", String.valueOf(data1.getAqi()));
        addElement(document, zone1Data, "category", data1.getAqiCategory());
        comparison.appendChild(zone1Data);

        // Zone 2
        Element zone2Data = document.createElement("zone2Data");
        addElement(document, zone2Data, "zone", data2.getZone());
        addElement(document, zone2Data, "aqi", String.valueOf(data2.getAqi()));
        addElement(document, zone2Data, "category", data2.getAqiCategory());
        comparison.appendChild(zone2Data);

        // Résultat de comparaison
        String betterZone = data1.getAqi() < data2.getAqi() ? data1.getZone() : data2.getZone();
        int difference = Math.abs(data1.getAqi() - data2.getAqi());

        addElement(document, comparison, "betterZone", betterZone);
        addElement(document, comparison, "difference", String.valueOf(difference));

        return response;
    }

    private Element createErrorResponse(String errorMessage) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.newDocument();

        Element response = document.createElementNS(NAMESPACE_URI, "ErrorResponse");
        addElement(document, response, "error", errorMessage);
        addElement(document, response, "timestamp",
                java.time.LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        return response;
    }


}