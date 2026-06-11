package com.example.weatherapp.mapper;

import com.example.weatherapp.model.WeatherObservation;
import com.example.weatherapp.model.api.WeatherListResponse;
import com.example.weatherapp.model.api.WeatherStationResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class WeatherResponseMapper {

    public WeatherStationResponse map(WeatherObservation obs) {
        if (obs == null) {
            return null;
        }
        return new WeatherStationResponse(
                obs.stationId(),
                obs.stationName(),
                obs.temperature(),
                "°C",
                obs.humidity(),
                obs.pressureHpa(),
                obs.windSpeedMs(),
                obs.windDirection(),
                obs.cloudCover(),
                obs.weatherPhenomenon(),
                obs.observedAt()
        );
    }

    public WeatherListResponse mapAll(List<WeatherObservation> observations, int limit, int offset) {
        int total = observations.size();
        List<WeatherStationResponse> page = observations.stream()
                .skip(offset)
                .limit(limit)
                .map(this::map)
                .toList();
        return new WeatherListResponse(page, total, limit, offset);
    }
}

