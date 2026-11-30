package com.example.ai_gateway.client;

import com.example.ai_gateway.exception.AIClientException;
import com.example.ai_gateway.exception.ProviderException;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.Map;

public final class APIClient {

    private APIClient() {
    }

    public static Map sendRequest(Object body, RestClient restClient) {
        try {
            Map response = restClient.post()
                    .body(body)
                    .retrieve()
                    .onStatus(status -> status.value() == 429 || status.is5xxServerError(), ((request, res) -> {
                        throw new ProviderException("AI provider returned an error. Status code: " + res.getStatusCode(), res.getStatusCode().value());
                    }))
                    .onStatus(HttpStatusCode::isError, (request, res) -> {
                        throw new AIClientException("AI provider returned an error. Status code: " + res.getStatusCode());
                    })
                    .body(Map.class);
            if (response == null) {
                throw new AIClientException("AI provider returned an empty response");
            }
            return response;
        } catch (ResourceAccessException ex) {
            throw new ProviderException("Could not reach AI provider: " + ex.getMessage(), 504);
        }
    }
}
