package com.example.weatherapp.mapper;

import com.example.weatherapp.model.WeatherObservation;
import com.example.weatherapp.model.arso.ArsoMetData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@Component
public class ArsoWeatherMapper {

    private static final Logger log = LoggerFactory.getLogger(ArsoWeatherMapper.class);

    public WeatherObservation map(ArsoMetData source) {
        if (source == null) {
            return null;
        }
        log.trace("Mapping ArsoMetData stationId={}", source.getStationId());
        return new WeatherObservation(
                source.getStationId(),
                source.getStationName(),
                parseDecimal(source.getTemperature()),
                parseInteger(source.getHumidity()),
                parseDecimal(source.getPressure()),
                parseDecimal(source.getWindSpeed()),
                source.getWindDirection(),
                source.getCloudCover(),
                source.getWeatherPhenomenon(),
                parseDateTime(source.getValidTime())
        );
    }

    public List<WeatherObservation> mapAll(List<ArsoMetData> sources) {
        if (sources == null) {
            return List.of();
        }
        return sources.stream()
                .map(this::map)
                .toList();
    }

    private static BigDecimal parseDecimal(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            log.trace("Could not parse decimal value: '{}'", value);
            return null;
        }
    }

    private static Integer parseInteger(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            BigDecimal decimal = parseDecimal(value);
            if (decimal != null) {
                return decimal.intValue();
            }
            log.trace("Could not parse integer value: '{}'", value);
            return null;
        }
    }

    private static OffsetDateTime parseDateTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return OffsetDateTime.parse(value.trim());
        } catch (DateTimeParseException e) {
            // try without offset (assume UTC)
            try {
                return OffsetDateTime.parse(value.trim() + "Z",
                        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssX"));
            } catch (DateTimeParseException ex) {
                log.trace("Could not parse datetime value: '{}'", value);
                return null;
            }
        }
    }
}

