# 🌫️ Air Quality SOAP Service - Smart City Platform

[![Java](https://img.shields.io/badge/Java-17-blue.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.8-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![MongoDB](https://img.shields.io/badge/MongoDB-6.0-green.svg)](https://www.mongodb.com/)
[![SOAP](https://img.shields.io/badge/SOAP-Web%20Services-orange.svg)](https://spring.io/projects/spring-ws)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

## 📋 Table of Contents
- [Project Overview](#-project-overview)
- [Features](#-features)
- [Technologies](#-technologies)
- [Architecture](#-architecture)
- [Installation](#-installation)
- [API Endpoints](#-api-endpoints)
- [SOAP Testing](#-soap-testing)
- [Project Structure](#-project-structure)
- [Docker](#-docker)
- [Academic Context](#-academic-context)
- [Authors](#-authors)
- [License](#-license)

## 🏙️ Project Overview

**SOAP Web Service** for air quality monitoring in smart cities. Part of a **Service Oriented Computing** project (3rd year Computer Engineering - 2025/2026).

This service provides Tunisian citizens with real-time air quality information including:
- Air Quality Index (AQI) for different zones
- Detailed pollutant levels (PM2.5, PM10, NO₂, CO₂, O₃, SO₂)
- Air quality comparison between zones
- Health recommendations based on pollution levels

## ✨ Features

### 🌫️ Air Quality Monitoring
- ✅ **AQI Calculation** - Real-time air quality indices
- ✅ **Pollutant Tracking** - All major pollutants with safety limits
- ✅ **Zone Comparison** - Compare air quality between different areas
- ✅ **Health Advice** - Personalized recommendations based on pollution

### 🔧 Technical Features
- ✅ **SOAP Web Services** - Full WSDL specification
- ✅ **MongoDB Integration** - NoSQL database for air quality data
- ✅ **Spring Boot** - Modern Java framework
- ✅ **Docker Ready** - Containerized deployment
- ✅ **REST Debug Endpoints** - Additional API for testing
- ✅ **Data Initialization** - Tunisian dataset included

### 🇹🇳 Tunisian Dataset
- Realistic data for Tunisian cities
- Multiple zones: Tunis Centre, La Marsa, Ben Arous, Ariana, La Manouba
- Industrial, coastal, urban, and residential areas
- Seasonal pollution patterns simulated

## 🛠️ Technologies

| Technology | Version | Purpose |
|------------|---------|---------|
| **Java** | 17 | Main programming language |
| **Spring Boot** | 3.5.8 | Application framework |
| **Spring Web Services** | 4.0.0 | SOAP web services |
| **MongoDB** | 6.0+ | NoSQL database |
| **JAXB** | 4.0.0 | XML binding |
| **Lombok** | 1.18.30 | Code generation |
| **Docker** | 24.0+ | Containerization |
| **Maven** | 3.9+ | Dependency management |


## 🚀 Installation

### Prerequisites
- Java 17 or higher
- Maven 3.9+
- MongoDB 6.0+
- Docker (optional)

### Method 1: Local Development
```bash
# 1. Clone the repository
git clone https://github.com/azizsnd/airquality-soap.git
cd airquality-soap

# 2. Start MongoDB
mongod

# 3. Build and run the application
mvn clean package
java -jar target/airquality-0.0.1-SNAPSHOT.jar

# 4. Access the application
# SOAP WSDL: http://localhost:8082/ws/airquality.wsdl
# Debug API: http://localhost:8082/api/airquality/debug
```
### SOAP Endpoints
WSDL: http://localhost:8082/ws/airquality.wsdl

SOAP Service: http://localhost:8082/ws

Available Operations:
GetAirQuality - Get air quality data for a specific zone

CompareAirQuality - Compare air quality between two zones

### SOAP Testing
Using Postman
"Content-Type: text/xml"
"SOAPAction: http://cityservices.com/GetAirQuality" 
```bash
xml
<!-- GetAirQualityRequest -->
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:air="http://cityservices.com/airquality">
   <soapenv:Header/>
   <soapenv:Body>
      <air:GetAirQualityRequest>
         <air:zone>Tunis Centre</air:zone>
         <air:includePollutants>true</air:includePollutants>
      </air:GetAirQualityRequest>
   </soapenv:Body>
</soapenv:Envelope>
```

### 🎓 Academic Context
This project is part of the Service Oriented Computing course for 3rd year Computer Engineering students.

### Course Objectives:
Understand SOAP web services architecture

Implement WSDL-based services

Integrate with NoSQL databases

Containerize microservices

Document technical specifications

### Project Requirements:
✅ Implement at least 4 services with different protocols (REST, SOAP, GraphQL, gRPC)

✅ This service: SOAP protocol for air quality

✅ Use MongoDB for data persistence

✅ Provide WSDL documentation

✅ Docker containerization

✅ Comprehensive testing
