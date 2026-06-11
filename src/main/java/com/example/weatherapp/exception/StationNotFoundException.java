package com.example.weatherapp.exception;

public class StationNotFoundException extends WeatherAppException {

    private final String stationId;

    public StationNotFoundException(String stationId) {
        super("No weather station found with ID '" + stationId + "'");
        this.stationId = stationId;
    }

    public String getStationId() {
        return stationId;
    }
}

