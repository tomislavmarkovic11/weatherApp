package com.example.weatherapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient restClient(ArsoProperties arsoProperties) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(arsoProperties.getConnectTimeoutMs()));
        factory.setReadTimeout(Duration.ofMillis(arsoProperties.getReadTimeoutMs()));

        return RestClient.builder()
                .requestFactory(factory)
                .build();
    }
}

