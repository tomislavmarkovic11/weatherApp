package com.example.weatherapp.mapper;

import com.example.weatherapp.model.WeatherObservation;
import com.example.weatherapp.model.arso.ArsoMetData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ArsoWeatherMapperTest {

    private ArsoWeatherMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ArsoWeatherMapper();
    }

    @Test
    void map_fullRecord_allFieldsMapped() {
        ArsoMetData data = new ArsoMetData();
        data.setStationId("LJUBL-ANA_BEZIGRAD");
        data.setStationName("Ljubljana - Bežigrad");
        data.setTemperature("18.4");
        data.setHumidity("62");
        data.setPressure("1013.2");
        data.setWindSpeed("3.2");
        data.setWindDirection("S");
        data.setCloudCover("Pretežno jasno");
        data.setWeatherPhenomenon("Brez padavin");
        data.setValidTime("2026-06-10T10:00:00+02:00");

        WeatherObservation result = mapper.map(data);

        assertThat(result.stationId()).isEqualTo("LJUBL-ANA_BEZIGRAD");
        assertThat(result.stationName()).isEqualTo("Ljubljana - Bežigrad");
        assertThat(result.temperature()).isEqualByComparingTo(new BigDecimal("18.4"));
        assertThat(result.humidity()).isEqualTo(62);
        assertThat(result.pressureHpa()).isEqualByComparingTo(new BigDecimal("1013.2"));
        assertThat(result.windSpeedMs()).isEqualByComparingTo(new BigDecimal("3.2"));
        assertThat(result.windDirection()).isEqualTo("S");
        assertThat(result.cloudCover()).isEqualTo("Pretežno jasno");
        assertThat(result.weatherPhenomenon()).isEqualTo("Brez padavin");
        assertThat(result.observedAt()).isNotNull();
    }

    @Test
    void map_nullTemperature_temperatureIsNull() {
        ArsoMetData data = new ArsoMetData();
        data.setStationId("TEST");
        data.setTemperature(null);

        WeatherObservation result = mapper.map(data);

        assertThat(result.temperature()).isNull();
    }

    @Test
    void map_blankTemperature_temperatureIsNull() {
        ArsoMetData data = new ArsoMetData();
        data.setStationId("TEST");
        data.setTemperature("   ");

        WeatherObservation result = mapper.map(data);

        assertThat(result.temperature()).isNull();
    }

    @Test
    void map_malformedNumber_fieldIsNull() {
        ArsoMetData data = new ArsoMetData();
        data.setStationId("TEST");
        data.setTemperature("N/A");

        WeatherObservation result = mapper.map(data);

        assertThat(result.temperature()).isNull();
    }

    @Test
    void map_nullValidTime_observedAtIsNull() {
        ArsoMetData data = new ArsoMetData();
        data.setStationId("TEST");
        data.setValidTime(null);

        WeatherObservation result = mapper.map(data);

        assertThat(result.observedAt()).isNull();
    }

    @Test
    void mapAll_emptyList_returnsEmptyList() {
        List<WeatherObservation> result = mapper.mapAll(List.of());
        assertThat(result).isEmpty();
    }

    @Test
    void map_extremeTemperatureNegative_parsedCorrectly() {
        ArsoMetData data = new ArsoMetData();
        data.setStationId("TEST");
        data.setTemperature("-40.0");

        WeatherObservation result = mapper.map(data);

        assertThat(result.temperature()).isEqualByComparingTo(new BigDecimal("-40.0"));
    }

    @Test
    void map_extremeTemperaturePositive_parsedCorrectly() {
        ArsoMetData data = new ArsoMetData();
        data.setStationId("TEST");
        data.setTemperature("50.0");

        WeatherObservation result = mapper.map(data);

        assertThat(result.temperature()).isEqualByComparingTo(new BigDecimal("50.0"));
    }
}

