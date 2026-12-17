
package com.revive.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class GeminiConfig {

    @Value("${gemini.api.key:}")
    private String apiKey;

    @Value("${gemini.api.model:}")
    private String model;

    @PostConstruct
    public void validateConfiguration() {

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "GEMINI_API_KEY is missing. Configure it as an environment variable."
            );
        }

        if (model == null || model.isBlank()) {
            throw new IllegalStateException(
                    "GEMINI_API_MODEL is missing. Configure a supported Gemini model."
            );
        }

        if (!model.matches("[a-zA-Z0-9._-]+")) {
            throw new IllegalStateException(
                    "Invalid Gemini model configuration."
            );
        }
    }

    @Bean
    public RestClient geminiRestClient() {

        SimpleClientHttpRequestFactory requestFactory =
                new SimpleClientHttpRequestFactory();

        requestFactory.setConnectTimeout(Duration.ofSeconds(10));
        requestFactory.setReadTimeout(Duration.ofSeconds(45));

        return RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com/v1beta")
                .defaultHeader("x-goog-api-key", apiKey)
                .defaultHeader(
                        HttpHeaders.CONTENT_TYPE,
                        MediaType.APPLICATION_JSON_VALUE
                )
                .requestFactory(requestFactory)
                .build();
    }

    public String getModel() {
        return model;
    }
}
