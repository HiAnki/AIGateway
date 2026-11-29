package com.example.ai_gateway.provider;

import com.example.ai_gateway.client.APIClient;
import com.example.ai_gateway.dto.ChatRequest;
import com.example.ai_gateway.dto.ChatResponse;
import com.example.ai_gateway.dto.GeminiRequest;
import com.example.ai_gateway.util.Constants;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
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

    @Override
    public ChatResponse chat(ChatRequest request) {
        GeminiRequest geminiRequest = new GeminiRequest(request.model(), request.inputMessage());
        Map response = APIClient.sendRequest(geminiRequest, restClient);
        String responseModel = response != null && response.get("model") != null ? response.get("model").toString() : "unknown";
        List<Map> steps = response != null && response.get("steps") != null ? (List<Map>) response.get("steps") : null;

        StringBuilder content = new StringBuilder();

        for (Map step : steps) {
            if (step.get("content") != null) {
                content = getContentFromStep(step, content);
            }
        }

        return new ChatResponse(content.toString(), responseModel);
    }

    @Override
    public boolean supports(String model) {
        return Constants.SUPPORTED_GEMINI_MODELS.contains(model);
    }

    private StringBuilder getContentFromStep(Map step, StringBuilder content) {
        List<Map> contentList = (List<Map>) step.get("content");
        for (Map contentItem : contentList) {
            if (contentItem.get("type") != null && "text".equals(contentItem.get("type").toString())) {
                content.append(contentItem.get("text").toString());
            }
        }
        return content;
    }
}
