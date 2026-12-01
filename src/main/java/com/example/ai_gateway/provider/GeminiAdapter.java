package com.example.ai_gateway.provider;

import com.example.ai_gateway.client.APIClient;
import com.example.ai_gateway.dto.ChatRequest;
import com.example.ai_gateway.dto.ChatResponse;
import com.example.ai_gateway.dto.GeminiRequest;
import com.example.ai_gateway.exception.AIClientException;
import com.example.ai_gateway.exception.ProviderException;
import com.example.ai_gateway.util.Constants;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class GeminiAdapter implements providerAdapter {

    private final RestClient restClient;

    GeminiAdapter(@Qualifier("geminiRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Retryable(includes = ProviderException.class, maxRetries = 2, delay = 500, multiplier = 2)
    @Override
    public ChatResponse chat(ChatRequest request) {
        System.out.println("GeminiAdapter: chat called with request model: " + request.model());
        GeminiRequest geminiRequest = new GeminiRequest(request.model(), request.inputMessage());
        Map response = APIClient.sendRequest(geminiRequest, restClient);
        String responseModel = response.get("model") != null ? response.get("model").toString() : "unknown";

        if (!(response.get("steps") instanceof List<?> steps)) {
            throw new AIClientException("Gemini response has no steps");
        }

        StringBuilder content = new StringBuilder();
        for (Object step : steps) {
            if (step instanceof Map<?, ?> stepMap) {
                getContentFromStep(stepMap, content);
            }
        }

        return new ChatResponse(content.toString(), responseModel);
    }

    @Override
    public boolean supports(String model) {
        return Constants.SUPPORTED_GEMINI_MODELS.contains(model);
    }

    private void getContentFromStep(Map<?, ?> step, StringBuilder content) {
        if (!(step.get("content") instanceof List<?> contentList)) {
            return;
        }
        for (Object item : contentList) {
            if (item instanceof Map<?, ?> contentItem
                    && "text".equals(contentItem.get("type"))
                    && contentItem.get("text") != null) {
                content.append(contentItem.get("text"));
            }
        }
    }
}
