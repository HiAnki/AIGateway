package com.example.ai_gateway.service;

import com.example.ai_gateway.dto.ChatRequest;
import com.example.ai_gateway.dto.ChatResponse;
import com.example.ai_gateway.exception.ProviderException;
import com.example.ai_gateway.provider.ProviderAdapterFactory;
import com.example.ai_gateway.provider.providerAdapter;
import com.example.ai_gateway.util.Constants;
import org.springframework.stereotype.Service;


@Service
public class ChatService {

    private final ProviderAdapterFactory factory;

    ChatService(ProviderAdapterFactory factory) {
        this.factory = factory;
    }

    public ChatResponse chat(ChatRequest request) {
        String model = request.model() != null ? request.model() : Constants.DEFAULT_GEMINI_MODEL;
        providerAdapter provider = factory.getProviderAdapter(model);
        ChatResponse response;
        try {
            response = provider.chat(new ChatRequest(model, request.inputMessage()));
        } catch (ProviderException exception) {
            // try other provider if the first one fails
            response = tryDefaultModels(request, model);
        }
        return response;
    }

    private ChatResponse tryDefaultModels(ChatRequest request, String model) {
        if (!Constants.DEFAULT_GEMINI_MODEL.equals(model)) {
            providerAdapter geminiProvider = factory.getProviderAdapter(Constants.DEFAULT_GEMINI_MODEL);
            try {
                return geminiProvider.chat(new ChatRequest(Constants.DEFAULT_GEMINI_MODEL, request.inputMessage()));
            } catch (ProviderException exception) {
                // ignore
            }
        }
        if (!Constants.DEFAULT_GROQ_MODEL.equals(model)) {
            providerAdapter groqProvider = factory.getProviderAdapter(Constants.DEFAULT_GROQ_MODEL);
            try {
                return groqProvider.chat(new ChatRequest(Constants.DEFAULT_GROQ_MODEL, request.inputMessage()));
            } catch (ProviderException exception) {
                // ignore
            }
        }
        throw new ProviderException("No provider available", 500);
    }
}





