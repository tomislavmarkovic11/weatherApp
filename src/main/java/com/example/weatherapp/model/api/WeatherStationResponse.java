package com.example.weatherapp.model.api;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record WeatherStationResponse(
        String stationId,
        String stationName,
        BigDecimal temperature,
        String temperatureUnit,
        Integer humidity,
        BigDecimal pressureHpa,
        BigDecimal windSpeedMs,
        String windDirection,
        String cloudCover,
        String weatherPhenomenon,
        OffsetDateTime observedAt
) {}

