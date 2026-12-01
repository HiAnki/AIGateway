package com.example.ai_gateway.provider;

import com.example.ai_gateway.client.APIClient;
import com.example.ai_gateway.dto.ChatRequest;
import com.example.ai_gateway.dto.ChatResponse;
import com.example.ai_gateway.dto.GroqRequest;
import com.example.ai_gateway.dto.GroqRequestMessage;
import com.example.ai_gateway.exception.AIClientException;
import com.example.ai_gateway.exception.ProviderException;
import com.example.ai_gateway.util.Constants;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Component
public class GroqAdapter implements providerAdapter{

    private final RestClient restClient;

    GroqAdapter(@Qualifier("groqRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Retryable(includes = ProviderException.class, maxRetries = 2, delay = 500, multiplier = 2)
    @Override
    public ChatResponse chat(ChatRequest request) {
        GroqRequestMessage message = new GroqRequestMessage("user", request.inputMessage());
        GroqRequest groqRequest = new GroqRequest(request.model(), Arrays.asList(message));
        Map response = APIClient.sendRequest(groqRequest, restClient);
        return getGroqChatResponse(response);
    }

    private ChatResponse getGroqChatResponse(Map response) {
        String responseModel = response.get("model") != null ? response.get("model").toString() : "unknown";

        if (!(response.get("choices") instanceof List<?> choices) || choices.isEmpty()) {
            throw new AIClientException("Groq response has no choices");
        }

        if (!(choices.get(0) instanceof Map<?, ?> choice)
                || !(choice.get("message") instanceof Map<?, ?> message)
                || message.get("content") == null) {
            throw new AIClientException("Groq response has no message content");
        }

        return new ChatResponse(message.get("content").toString(), responseModel);
    }

    @Override
    public boolean supports(String model) {
        return Constants.SUPPORTED_GROQ_MODELS.contains(model);
    }
}
