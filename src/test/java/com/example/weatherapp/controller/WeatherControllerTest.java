package com.example.weatherapp.controller;

import com.example.weatherapp.exception.ArsoUnavailableException;
import com.example.weatherapp.exception.GlobalExceptionHandler;
import com.example.weatherapp.exception.StationNotFoundException;
import com.example.weatherapp.model.api.WeatherListResponse;
import com.example.weatherapp.model.api.WeatherStationResponse;
import com.example.weatherapp.service.WeatherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WeatherController.class)
@Import(GlobalExceptionHandler.class)
class WeatherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WeatherService weatherService;

    private WeatherStationResponse sampleStation(String id) {
        return new WeatherStationResponse(id, "Station " + id,
                new BigDecimal("20.0"), "°C", 55,
                new BigDecimal("1010.0"), new BigDecimal("2.0"),
                "N", "Jasno", "Brez padavin", OffsetDateTime.now());
    }

    @Test
    void getAllWeather_returns200() throws Exception {
        when(weatherService.getAllWeather(anyInt(), anyInt())).thenReturn(
                new WeatherListResponse(List.of(sampleStation("S1")), 1, 100, 0));

        mockMvc.perform(get("/api/v1/weather"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.data[0].stationId").value("S1"));
    }

    @Test
    void getAllWeather_withPagination_returns200() throws Exception {
        when(weatherService.getAllWeather(5, 10)).thenReturn(
                new WeatherListResponse(List.of(), 100, 5, 10));

        mockMvc.perform(get("/api/v1/weather?limit=5&offset=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.limit").value(5))
                .andExpect(jsonPath("$.offset").value(10));
    }

    @Test
    void getStationWeather_returns200() throws Exception {
        when(weatherService.getStationWeather("LJUBL-ANA_BEZIGRAD")).thenReturn(
                sampleStation("LJUBL-ANA_BEZIGRAD"));

        mockMvc.perform(get("/api/v1/weather/LJUBL-ANA_BEZIGRAD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stationId").value("LJUBL-ANA_BEZIGRAD"));
    }

    @Test
    void getStationWeather_notFound_returns404() throws Exception {
        when(weatherService.getStationWeather(anyString())).thenThrow(
                new StationNotFoundException("UNKNOWN"));

        mockMvc.perform(get("/api/v1/weather/UNKNOWN"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType("application/problem+json"))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void getStationWeather_arsoUnavailable_returns503WithRetryAfter() throws Exception {
        when(weatherService.getStationWeather(anyString())).thenThrow(
                new ArsoUnavailableException("unavailable", new RuntimeException("timeout")));

        mockMvc.perform(get("/api/v1/weather/TEST"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().contentType("application/problem+json"))
                .andExpect(header().string("Retry-After", "60"))
                .andExpect(jsonPath("$.status").value(503));
    }

    @Test
    void getStationWeather_invalidFormat_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/weather/invalid!station"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType("application/problem+json"));
    }
}

