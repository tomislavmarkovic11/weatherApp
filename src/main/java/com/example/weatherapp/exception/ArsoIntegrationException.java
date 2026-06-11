package com.example.weatherapp.exception;

public class ArsoIntegrationException extends WeatherAppException {

    public ArsoIntegrationException(String message) {
        super(message);
    }

    public ArsoIntegrationException(String message, Throwable cause) {
        super(message, cause);
    }
}

