package com.example.ai_gateway.exception;

// Thrown when the client's request is invalid; GlobalExceptionHandler turns it into a 400
public class InvalidRequestException extends RuntimeException {
    public InvalidRequestException(String message) {
        super(message);
    }
}
