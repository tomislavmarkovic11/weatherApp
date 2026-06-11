package com.example.weatherapp.service;

import com.example.weatherapp.client.ArsoClient;
import com.example.weatherapp.config.CacheConfig;
import com.example.weatherapp.exception.StationNotFoundException;
import com.example.weatherapp.mapper.WeatherResponseMapper;
import com.example.weatherapp.model.WeatherObservation;
import com.example.weatherapp.model.api.WeatherListResponse;
import com.example.weatherapp.model.api.WeatherStationResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class WeatherService {

    private static final Logger log = LoggerFactory.getLogger(WeatherService.class);

    private final ArsoClient arsoClient;
    private final WeatherResponseMapper responseMapper;

    public WeatherService(ArsoClient arsoClient, WeatherResponseMapper responseMapper) {
        this.arsoClient = arsoClient;
        this.responseMapper = responseMapper;
    }

    @Cacheable(CacheConfig.WEATHER_ALL_CACHE)
    public WeatherListResponse getAllWeather(int limit, int offset) {
        log.debug("getAllWeather called with limit={}, offset={}", limit, offset);
        List<WeatherObservation> observations = arsoClient.fetchAllStations();
        return responseMapper.mapAll(observations, limit, offset);
    }

    @Cacheable(value = CacheConfig.WEATHER_STATION_CACHE, key = "#stationId")
    public WeatherStationResponse getStationWeather(String stationId) {
        log.debug("getStationWeather called for stationId={}", stationId);
        Optional<WeatherObservation> observation = arsoClient.fetchStation(stationId);
        return observation
                .map(responseMapper::map)
                .orElseThrow(() -> new StationNotFoundException(stationId));
    }
}

