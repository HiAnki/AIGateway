package com.example.ai_gateway.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class GeminiClientConfig {

    private final String geminiApiUrl = "https://generativelanguage.googleapis.com/v1beta/interactions";


    @Bean
    public RestClient geminiRestClient(@Value("${gemini.api.key}") String geminiApiKey) {
        return RestClient.builder()
                .baseUrl(geminiApiUrl)
                .defaultHeader("x-goog-api-key", geminiApiKey)
                .build();
    }
}
