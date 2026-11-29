package com.example.ai_gateway.exception;

import com.example.ai_gateway.dto.ExcepitonBody;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UnsupportedModelException.class)
    public ResponseEntity<ExcepitonBody> handleUnsupportedModelException(UnsupportedModelException ex) {
        ExcepitonBody body = new ExcepitonBody(ex.getMessage(), 400L);
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(AIClientException.class)
    public ResponseEntity<ExcepitonBody> handleAIClientException(AIClientException ex) {
        ExcepitonBody body = new ExcepitonBody(ex.getMessage(), 500L);
        return ResponseEntity.internalServerError().body(body);
    }
}
