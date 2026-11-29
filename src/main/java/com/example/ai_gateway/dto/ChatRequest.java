package com.example.ai_gateway.dto;

import jakarta.validation.constraints.NotNull;

public record ChatRequest(String model, @NotNull String inputMessage) {
}
