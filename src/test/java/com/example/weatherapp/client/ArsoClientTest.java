package com.example.weatherapp.client;

import com.example.weatherapp.config.ArsoProperties;
import com.example.weatherapp.exception.ArsoIntegrationException;
import com.example.weatherapp.exception.ArsoParsingException;
import com.example.weatherapp.exception.ArsoUnavailableException;
import com.example.weatherapp.exception.StationNotFoundException;
import com.example.weatherapp.mapper.ArsoWeatherMapper;
import com.example.weatherapp.model.WeatherObservation;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ArsoClientTest {

    WireMockServer wireMock;
    ArsoClient arsoClient;

    private static final String VALID_XML = """
            <?xml version="1.0" encoding="UTF-8"?>
            <data>
              <metData>
                <domain_meteosiId>LJUBL-ANA_BEZIGRAD</domain_meteosiId>
                <domain_title>Ljubljana - Bežigrad</domain_title>
                <t>18.4</t>
                <rh>62</rh>
                <p>1013.2</p>
                <ff_val>3.2</ff_val>
                <dd_shortText>S</dd_shortText>
                <nn_shortText>Pretežno jasno</nn_shortText>
                <wwsyn_shortText>Brez padavin</wwsyn_shortText>
                <valid>2026-06-10T10:00:00+02:00</valid>
              </metData>
            </data>
            """;

    @BeforeEach
    void setUp() {
        wireMock = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());
        wireMock.start();

        ArsoProperties props = new ArsoProperties();
        props.setBaseUrl("http://localhost:" + wireMock.port());
        props.setConnectTimeoutMs(3000);
        props.setReadTimeoutMs(5000);
        props.setRetryMaxAttempts(1); // 1 attempt in tests to keep them fast

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(3000));
        factory.setReadTimeout(Duration.ofMillis(5000));

        RestClient restClient = RestClient.builder().requestFactory(factory).build();
        arsoClient = new ArsoClient(restClient, props, new ArsoWeatherMapper());
    }

    @AfterEach
    void tearDown() {
        wireMock.stop();
    }

    @Test
    void fetchAllStations_success_returnsObservations() {
        wireMock.stubFor(get(urlEqualTo("/observationAms_latest.xml"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/xml")
                        .withBody(VALID_XML)));

        List<WeatherObservation> result = arsoClient.fetchAllStations();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).stationId()).isEqualTo("LJUBL-ANA_BEZIGRAD");
        assertThat(result.get(0).temperature()).isNotNull();
    }

    @Test
    void fetchAllStations_http500_throwsArsoIntegrationException() {
        wireMock.stubFor(get(urlEqualTo("/observationAms_latest.xml"))
                .willReturn(aResponse().withStatus(500)));

        assertThatThrownBy(() -> arsoClient.fetchAllStations())
                .isInstanceOf(ArsoIntegrationException.class);
    }

    @Test
    void fetchAllStations_malformedXml_throwsArsoParsingException() {
        wireMock.stubFor(get(urlEqualTo("/observationAms_latest.xml"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody("<<< this is not valid XML >>>")));

        assertThatThrownBy(() -> arsoClient.fetchAllStations())
                .isInstanceOf(ArsoParsingException.class);
    }

    @Test
    void fetchStation_success_returnsObservation() {
        wireMock.stubFor(get(urlEqualTo("/observationAms_LJUBL-ANA_BEZIGRAD_latest.xml"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/xml")
                        .withBody(VALID_XML)));

        Optional<WeatherObservation> result = arsoClient.fetchStation("LJUBL-ANA_BEZIGRAD");

        assertThat(result).isPresent();
        assertThat(result.get().stationId()).isEqualTo("LJUBL-ANA_BEZIGRAD");
    }

    @Test
    void fetchStation_http404_throwsStationNotFoundException() {
        wireMock.stubFor(get(urlEqualTo("/observationAms_UNKNOWN_latest.xml"))
                .willReturn(aResponse().withStatus(404)));

        assertThatThrownBy(() -> arsoClient.fetchStation("UNKNOWN"))
                .isInstanceOf(StationNotFoundException.class)
                .hasMessageContaining("UNKNOWN");
    }

    @Test
    void fetchStation_http500_throwsArsoIntegrationException() {
        wireMock.stubFor(get(urlEqualTo("/observationAms_TEST_latest.xml"))
                .willReturn(aResponse().withStatus(500)));

        assertThatThrownBy(() -> arsoClient.fetchStation("TEST"))
                .isInstanceOf(ArsoIntegrationException.class);
    }

    @Test
    void fetchStation_malformedXml_throwsArsoParsingException() {
        wireMock.stubFor(get(urlEqualTo("/observationAms_TEST_latest.xml"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody("not xml at all")));

        assertThatThrownBy(() -> arsoClient.fetchStation("TEST"))
                .isInstanceOf(ArsoParsingException.class);
    }

    @Test
    void fetchAllStations_timeout_throwsArsoUnavailableException() {
        wireMock.stubFor(get(urlEqualTo("/observationAms_latest.xml"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withFixedDelay(6000)
                        .withBody(VALID_XML)));

        // Override client with very short read timeout to trigger timeout fast
        ArsoProperties props = new ArsoProperties();
        props.setBaseUrl("http://localhost:" + wireMock.port());
        props.setConnectTimeoutMs(500);
        props.setReadTimeoutMs(500);
        props.setRetryMaxAttempts(1);

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(500));
        factory.setReadTimeout(Duration.ofMillis(500));
        RestClient shortTimeoutClient = RestClient.builder().requestFactory(factory).build();
        ArsoClient clientWithShortTimeout = new ArsoClient(shortTimeoutClient, props, new ArsoWeatherMapper());

        assertThatThrownBy(clientWithShortTimeout::fetchAllStations)
                .isInstanceOf(ArsoUnavailableException.class);
    }
}

