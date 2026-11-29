package com.example.ai_gateway.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class GroqClientConfig {

    private final String groqApiUrl = "https://api.groq.com/openai/v1/chat/completions";

    @Bean
    public RestClient groqRestClient(@Value("${groq.api.key}") String groqApiKey) {
        return RestClient.builder()
                .baseUrl(groqApiUrl)
                .defaultHeader("Authorization", "Bearer " + groqApiKey)
                .build();
    }
}
