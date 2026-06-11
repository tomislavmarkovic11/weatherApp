# Weather App

> A Spring Boot 3.5.14 REST API that serves current weather observations from ARSO (Agencija Republike Slovenije za okolje — Slovenian Environment Agency).

## Table of Contents
- [Overview](#overview)
- [Architecture](#architecture)
- [Prerequisites](#prerequisites)
- [Setup](#setup)
- [Configuration](#configuration)
- [Build](#build)
- [Run](#run)
- [Test](#test)
- [Docker](#docker)
- [API Reference](#api-reference)
- [Known Limitations](#known-limitations)

## Overview

Weather App is a Spring Boot REST API that fetches and exposes current weather observations from ARSO's public data feed. It provides two endpoints:
- `GET /api/v1/weather` — all stations with pagination
- `GET /api/v1/weather/{stationId}` — a single station

Data is cached in-process for 10 minutes to avoid excessive calls to ARSO.

## Architecture

```
HTTP Client
     │
     ▼
WeatherController      ← REST layer (validation, HTTP mapping)
     │
     ▼
WeatherService         ← Business logic + Caffeine cache
     │
     ▼
ArsoClient             ← ARSO HTTP integration (RestClient + retry)
     │ HTTP/XML
     ▼
ARSO External API
```


## Prerequisites

- Java 21+
- Maven 3.9+ (or use the included `./mvnw` wrapper)
- Docker (optional, for containerized deployment)

## Setup

```bash
git clone <repo-url>
cd weatherApp
```

## Configuration

All configuration can be overridden via environment variables:

| YAML Key | Env Variable | Default | Description |
|----------|-------------|---------|-------------|
| `arso.base-url` | `ARSO_BASE_URL` | ARSO public URL | Base URL for ARSO data feed |
| `arso.connect-timeout-ms` | `ARSO_CONNECT_TIMEOUT_MS` | `3000` | Connect timeout (ms) |
| `arso.read-timeout-ms` | `ARSO_READ_TIMEOUT_MS` | `5000` | Read timeout (ms) |
| `arso.retry-max-attempts` | `ARSO_RETRY_MAX_ATTEMPTS` | `3` | Max retry attempts |
| `arso.retry-delay-ms` | `ARSO_RETRY_DELAY_MS` | `500` | Initial retry delay (ms) |

## Build

```bash
./mvnw clean package
```

## Run

```bash
# Using Maven
./mvnw spring-boot:run

# Using the JAR
java -jar target/weatherApp-0.0.1-SNAPSHOT.jar
```

The API will be available at `http://localhost:8080`.

### Quick test

```bash
# All stations
curl http://localhost:8080/api/v1/weather

# With pagination
curl "http://localhost:8080/api/v1/weather?limit=5&offset=0"

# Single station
curl http://localhost:8080/api/v1/weather/LJUBL-ANA_BEZIGRAD
```

## Test

```bash
# Run all tests
./mvnw test

# With coverage report (output in target/site/jacoco/index.html)
./mvnw test jacoco:report
```

## Docker

```bash
# Build image
docker build -t weatherapp:latest .

# Run
docker run -p 8080:8080 weatherapp:latest

# With environment overrides
docker run -p 8080:8080 \
  -e ARSO_CONNECT_TIMEOUT_MS=5000 \
  -e SPRING_PROFILES_ACTIVE=prod \
  weatherapp:latest

# Using Docker Compose
docker compose up
```

## API Reference

The OpenAPI 3.1 specification is served at `http://localhost:8080/openapi.yaml`.

### Endpoints

#### `GET /api/v1/weather`

Returns current weather for all ARSO stations.

**Query parameters:**
- `limit` (int, 1–500, default 100) — max items
- `offset` (int, ≥0, default 0) — items to skip

**Response:** `200 OK` with `WeatherListResponse`

#### `GET /api/v1/weather/{stationId}`

Returns current weather for a single station.

**Path parameter:**
- `stationId` — ARSO station code, e.g. `LJUBL-ANA_BEZIGRAD` (uppercase letters, digits, `_`, `-`)

**Responses:**
- `200 OK` — `WeatherStationResponse`
- `400 Bad Request` — invalid station ID format
- `404 Not Found` — station not in ARSO dataset
- `502 Bad Gateway` — ARSO returned invalid data
- `503 Service Unavailable` — ARSO unreachable (includes `Retry-After: 60` header)

All error responses use RFC 7807 `application/problem+json`.

## Known Limitations

- No authentication on the API
- In-process Caffeine cache only (not distributed — each instance caches independently)
- ARSO weather descriptions are in Slovenian (sourced verbatim)
- Circuit breaker is a Phase 2 enhancement (currently only retry with exponential back-off)

