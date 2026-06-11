package com.example.weatherapp.client;

import com.example.weatherapp.config.ArsoProperties;
import com.example.weatherapp.exception.ArsoIntegrationException;
import com.example.weatherapp.exception.ArsoParsingException;
import com.example.weatherapp.exception.ArsoUnavailableException;
import com.example.weatherapp.exception.StationNotFoundException;
import com.example.weatherapp.mapper.ArsoWeatherMapper;
import com.example.weatherapp.model.WeatherObservation;
import com.example.weatherapp.model.arso.ArsoObservationsRoot;
import com.example.weatherapp.util.XmlParsingUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Optional;

@Component
public class ArsoClient {

    private static final Logger log = LoggerFactory.getLogger(ArsoClient.class);

    private final RestClient restClient;
    private final ArsoProperties arsoProperties;
    private final ArsoWeatherMapper mapper;

    public ArsoClient(RestClient restClient, ArsoProperties arsoProperties, ArsoWeatherMapper mapper) {
        this.restClient = restClient;
        this.arsoProperties = arsoProperties;
        this.mapper = mapper;
    }

    @Retryable(
            retryFor = ArsoIntegrationException.class,
            maxAttemptsExpression = "${arso.retry-max-attempts:3}",
            backoff = @Backoff(delayExpression = "${arso.retry-delay-ms:500}", multiplier = 2)
    )
    public List<WeatherObservation> fetchAllStations() {
        String url = arsoProperties.getBaseUrl() + "/observationAms_latest.xml";
        log.debug("Fetching all stations from ARSO: {}", url);
        long start = System.currentTimeMillis();

        try {
            String xml = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(String.class);

            log.debug("ARSO all-stations response received in {} ms", System.currentTimeMillis() - start);

            ArsoObservationsRoot root = XmlParsingUtil.unmarshal(xml, ArsoObservationsRoot.class);
            return mapper.mapAll(root.getMetDataList());

        } catch (ResourceAccessException e) {
            log.error("ARSO is unavailable (all stations): {}", e.getMessage());
            throw new ArsoUnavailableException("ARSO weather service is temporarily unavailable", e);
        } catch (ArsoParsingException e) {
            log.error("Failed to parse ARSO XML (all stations)", e);
            throw e;
        } catch (RestClientResponseException e) {
            log.error("ARSO returned HTTP {} (all stations)", e.getStatusCode());
            throw new ArsoIntegrationException("ARSO returned an unexpected response: " + e.getStatusCode(), e);
        }
    }

    @Retryable(
            retryFor = ArsoIntegrationException.class,
            exclude = StationNotFoundException.class,
            maxAttemptsExpression = "${arso.retry-max-attempts:3}",
            backoff = @Backoff(delayExpression = "${arso.retry-delay-ms:500}", multiplier = 2)
    )
    public Optional<WeatherObservation> fetchStation(String stationId) {
        String url = arsoProperties.getBaseUrl() + "/observationAms_" + stationId + "_latest.xml";
        log.debug("Fetching station {} from ARSO: {}", stationId, url);
        long start = System.currentTimeMillis();

        try {
            String xml = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(String.class);

            log.debug("ARSO station {} response received in {} ms", stationId, System.currentTimeMillis() - start);

            ArsoObservationsRoot root = XmlParsingUtil.unmarshal(xml, ArsoObservationsRoot.class);
            List<WeatherObservation> observations = mapper.mapAll(root.getMetDataList());
            return observations.stream().findFirst();

        } catch (ResourceAccessException e) {
            log.error("ARSO is unavailable (station {}): {}", stationId, e.getMessage());
            throw new ArsoUnavailableException("ARSO weather service is temporarily unavailable", e);
        } catch (ArsoParsingException e) {
            log.error("Failed to parse ARSO XML (station {})", stationId, e);
            throw e;
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                log.warn("Station {} not found in ARSO", stationId);
                throw new StationNotFoundException(stationId);
            }
            log.error("ARSO returned HTTP {} (station {})", e.getStatusCode(), stationId);
            throw new ArsoIntegrationException("ARSO returned an unexpected response: " + e.getStatusCode(), e);
        }
    }
}

