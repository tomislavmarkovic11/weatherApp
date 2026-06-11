package com.example.weatherapp.service;

import com.example.weatherapp.client.ArsoClient;
import com.example.weatherapp.exception.ArsoUnavailableException;
import com.example.weatherapp.exception.StationNotFoundException;
import com.example.weatherapp.mapper.WeatherResponseMapper;
import com.example.weatherapp.model.WeatherObservation;
import com.example.weatherapp.model.api.WeatherListResponse;
import com.example.weatherapp.model.api.WeatherStationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WeatherServiceTest {

    @Mock
    private ArsoClient arsoClient;

    private WeatherService weatherService;

    @BeforeEach
    void setUp() {
        weatherService = new WeatherService(arsoClient, new WeatherResponseMapper());
    }

    private WeatherObservation obs(String id) {
        return new WeatherObservation(id, "Station " + id, new BigDecimal("20.0"),
                55, new BigDecimal("1010.0"), new BigDecimal("2.0"),
                "N", "Jasno", "Brez padavin", OffsetDateTime.now());
    }

    @Test
    void getAllWeather_returnsAllStations() {
        when(arsoClient.fetchAllStations()).thenReturn(List.of(obs("A"), obs("B"), obs("C")));

        WeatherListResponse result = weatherService.getAllWeather(100, 0);

        assertThat(result.total()).isEqualTo(3);
        assertThat(result.data()).hasSize(3);
    }

    @Test
    void getAllWeather_emptyList_returnsEmptyList() {
        when(arsoClient.fetchAllStations()).thenReturn(List.of());

        WeatherListResponse result = weatherService.getAllWeather(100, 0);

        assertThat(result.data()).isEmpty();
        assertThat(result.total()).isEqualTo(0);
    }

    @Test
    void getStationWeather_knownStation_returnsData() {
        when(arsoClient.fetchStation("LJUBL-ANA_BEZIGRAD")).thenReturn(Optional.of(obs("LJUBL-ANA_BEZIGRAD")));

        WeatherStationResponse result = weatherService.getStationWeather("LJUBL-ANA_BEZIGRAD");

        assertThat(result.stationId()).isEqualTo("LJUBL-ANA_BEZIGRAD");
        assertThat(result.temperatureUnit()).isEqualTo("°C");
    }

    @Test
    void getStationWeather_unknownStation_throwsNotFound() {
        when(arsoClient.fetchStation("UNKNOWN")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> weatherService.getStationWeather("UNKNOWN"))
                .isInstanceOf(StationNotFoundException.class)
                .hasMessageContaining("UNKNOWN");
    }

    @Test
    void getStationWeather_clientThrows_propagatesException() {
        when(arsoClient.fetchStation("STATION")).thenThrow(
                new ArsoUnavailableException("ARSO unavailable", new RuntimeException("timeout")));

        assertThatThrownBy(() -> weatherService.getStationWeather("STATION"))
                .isInstanceOf(ArsoUnavailableException.class);
    }
}

