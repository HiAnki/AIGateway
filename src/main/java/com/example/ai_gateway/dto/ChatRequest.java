package com.example.ai_gateway.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(String model, @NotBlank(message = "inputMessage must not be blank") String inputMessage) {
}
