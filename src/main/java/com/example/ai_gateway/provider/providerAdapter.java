package com.example.ai_gateway.provider;

import com.example.ai_gateway.dto.ChatRequest;
import com.example.ai_gateway.dto.ChatResponse;

public interface providerAdapter {
    ChatResponse chat(ChatRequest request);

    boolean supports(String model);
}
