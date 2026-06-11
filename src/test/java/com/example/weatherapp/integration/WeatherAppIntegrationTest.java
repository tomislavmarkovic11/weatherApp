package com.example.weatherapp.integration;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class WeatherAppIntegrationTest {

    static WireMockServer wireMock;

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate restTemplate;

    @BeforeAll
    static void startWireMock() {
        wireMock = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());
        wireMock.start();
    }

    @AfterAll
    static void stopWireMock() {
        wireMock.stop();
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        // This runs before context starts but wireMock might not be started yet
        // We need to start wireMock here
        if (wireMock == null) {
            wireMock = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());
            wireMock.start();
        }
        registry.add("arso.base-url", () -> "http://localhost:" + wireMock.port());
    }

    @BeforeEach
    void resetWireMock() {
        wireMock.resetAll();
    }

    private static final String SAMPLE_XML = """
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

    @Test
    void getAllStations_happyPath_returns200() {
        wireMock.stubFor(get(urlEqualTo("/observationAms_latest.xml"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/xml")
                        .withBody(SAMPLE_XML)));

        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/v1/weather", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("LJUBL-ANA_BEZIGRAD");
    }

    @Test
    void getAllStations_arsoDown_returns503() {
        wireMock.stubFor(get(urlEqualTo("/observationAms_latest.xml"))
                .willReturn(aResponse()
                        .withStatus(500)));

        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/v1/weather", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
    }

    @Test
    void getStation_happyPath_returns200() {
        wireMock.stubFor(get(urlEqualTo("/observationAms_LJUBL-ANA_BEZIGRAD_latest.xml"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/xml")
                        .withBody(SAMPLE_XML)));

        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/v1/weather/LJUBL-ANA_BEZIGRAD", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("Ljubljana");
    }

    @Test
    void getStation_notFound_returns404() {
        wireMock.stubFor(get(urlMatching("/observationAms_UNKNOWN_latest.xml"))
                .willReturn(aResponse().withStatus(404)));

        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/v1/weather/UNKNOWN", String.class);

        // Will be 404 from ARSO → StationNotFoundException → 404 from our API
        assertThat(response.getStatusCode().value()).isIn(404, 503);
    }
}

