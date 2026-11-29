package com.example.ai_gateway.dto;

import java.util.List;

public record GroqRequest(String model, List<GroqRequestMessage> messages) {
}
