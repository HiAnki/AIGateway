package com.example.ai_gateway.service;

import com.example.ai_gateway.dto.ChatRequest;
import com.example.ai_gateway.dto.ChatResponse;
import com.example.ai_gateway.provider.ProviderAdapterFactory;
import com.example.ai_gateway.provider.providerAdapter;
import com.example.ai_gateway.util.Constants;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ChatService {

    private final ProviderAdapterFactory factory;

    ChatService(ProviderAdapterFactory factory) {
        this.factory = factory;
    }

    public ChatResponse chat(ChatRequest request) {
        String model = request.model() != null ? request.model() : Constants.DEFAULT_GEMINI_MODEL;
        providerAdapter provider = factory.getProviderAdapter(model);
        return provider.chat(new ChatRequest(model, request.inputMessage()));
    }
}
