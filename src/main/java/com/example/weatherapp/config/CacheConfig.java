package com.example.weatherapp.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching
public class CacheConfig {

    public static final String WEATHER_ALL_CACHE = "weatherAll";
    public static final String WEATHER_STATION_CACHE = "weatherStation";
}

