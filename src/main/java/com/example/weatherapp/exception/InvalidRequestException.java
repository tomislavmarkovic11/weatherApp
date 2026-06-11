package com.example.weatherapp.exception;

public class InvalidRequestException extends WeatherAppException {

    public InvalidRequestException(String message) {
        super(message);
    }
}

