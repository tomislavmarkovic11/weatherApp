package com.example.weatherapp.mapper;

import com.example.weatherapp.model.WeatherObservation;
import com.example.weatherapp.model.api.WeatherListResponse;
import com.example.weatherapp.model.api.WeatherStationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class WeatherResponseMapperTest {

    private WeatherResponseMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new WeatherResponseMapper();
    }

    private WeatherObservation sampleObservation(String stationId) {
        return new WeatherObservation(
                stationId,
                "Test Station",
                new BigDecimal("18.4"),
                62,
                new BigDecimal("1013.2"),
                new BigDecimal("3.2"),
                "S",
                "Pretežno jasno",
                "Brez padavin",
                OffsetDateTime.now()
        );
    }

    @Test
    void map_fullObservation_allFieldsMapped() {
        WeatherObservation obs = sampleObservation("LJUBL-ANA_BEZIGRAD");
        WeatherStationResponse result = mapper.map(obs);

        assertThat(result.stationId()).isEqualTo("LJUBL-ANA_BEZIGRAD");
        assertThat(result.stationName()).isEqualTo("Test Station");
        assertThat(result.temperature()).isEqualByComparingTo(new BigDecimal("18.4"));
        assertThat(result.temperatureUnit()).isEqualTo("°C");
        assertThat(result.humidity()).isEqualTo(62);
        assertThat(result.pressureHpa()).isEqualByComparingTo(new BigDecimal("1013.2"));
        assertThat(result.windSpeedMs()).isEqualByComparingTo(new BigDecimal("3.2"));
        assertThat(result.windDirection()).isEqualTo("S");
        assertThat(result.cloudCover()).isEqualTo("Pretežno jasno");
        assertThat(result.weatherPhenomenon()).isEqualTo("Brez padavin");
        assertThat(result.observedAt()).isNotNull();
    }

    @Test
    void mapAll_appliesPagination() {
        List<WeatherObservation> observations = List.of(
                sampleObservation("S1"),
                sampleObservation("S2"),
                sampleObservation("S3")
        );

        WeatherListResponse result = mapper.mapAll(observations, 2, 1);

        assertThat(result.total()).isEqualTo(3);
        assertThat(result.limit()).isEqualTo(2);
        assertThat(result.offset()).isEqualTo(1);
        assertThat(result.data()).hasSize(2);
        assertThat(result.data().get(0).stationId()).isEqualTo("S2");
    }

    @Test
    void mapAll_emptyList_returnsEmptyResponse() {
        WeatherListResponse result = mapper.mapAll(List.of(), 100, 0);

        assertThat(result.data()).isEmpty();
        assertThat(result.total()).isEqualTo(0);
    }

    @Test
    void mapAll_offsetBeyondSize_returnsEmptyData() {
        List<WeatherObservation> observations = List.of(sampleObservation("S1"));
        WeatherListResponse result = mapper.mapAll(observations, 100, 1000);

        assertThat(result.data()).isEmpty();
        assertThat(result.total()).isEqualTo(1);
    }
}

