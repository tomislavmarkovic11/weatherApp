package com.example.weatherapp.controller;

import com.example.weatherapp.model.api.WeatherListResponse;
import com.example.weatherapp.model.api.WeatherStationResponse;
import com.example.weatherapp.service.WeatherService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/weather")
@Validated
public class WeatherController {

    private static final Logger log = LoggerFactory.getLogger(WeatherController.class);

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping
    public ResponseEntity<WeatherListResponse> getAllStationsWeather(
            @RequestParam(defaultValue = "100") @Min(1) @Max(500) int limit,
            @RequestParam(defaultValue = "0") @Min(0) int offset) {
        log.info("GET /api/v1/weather limit={} offset={}", limit, offset);
        return ResponseEntity.ok(weatherService.getAllWeather(limit, offset));
    }

    @GetMapping("/{stationId}")
    public ResponseEntity<WeatherStationResponse> getStationWeather(
            @PathVariable @Pattern(regexp = "^[A-Z0-9_\\-]+$",
                    message = "Station ID must contain only uppercase letters, digits, underscores and hyphens")
            String stationId) {
        log.info("GET /api/v1/weather/{}", stationId);
        return ResponseEntity.ok(weatherService.getStationWeather(stationId));
    }
}

