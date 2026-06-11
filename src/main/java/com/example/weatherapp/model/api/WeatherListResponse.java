package com.example.weatherapp.model.api;

import java.util.List;

public record WeatherListResponse(
        List<WeatherStationResponse> data,
        int total,
        int limit,
        int offset
) {}

