package com.example.weatherapp.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record WeatherObservation(
        String stationId,
        String stationName,
        BigDecimal temperature,
        Integer humidity,
        BigDecimal pressureHpa,
        BigDecimal windSpeedMs,
        String windDirection,
        String cloudCover,
        String weatherPhenomenon,
        OffsetDateTime observedAt
) {}

