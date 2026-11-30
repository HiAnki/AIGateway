package com.example.ai_gateway.exception;

import lombok.Getter;

@Getter
public class ProviderException extends RuntimeException {
    private final int statusCode;

    public ProviderException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

}
