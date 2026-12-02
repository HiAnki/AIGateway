package com.example.ai_gateway.exception;

import com.example.ai_gateway.dto.ExcepitonBody;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UnsupportedModelException.class)
    public ResponseEntity<ExcepitonBody> handleUnsupportedModelException(UnsupportedModelException ex) {
        ExcepitonBody body = new ExcepitonBody(ex.getMessage(), 400);
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(AIClientException.class)
    public ResponseEntity<ExcepitonBody> handleAIClientException(AIClientException ex) {
        ExcepitonBody body = new ExcepitonBody(ex.getMessage(), 500);
        return ResponseEntity.internalServerError().body(body);
    }

    @ExceptionHandler(ProviderException.class)
    public ResponseEntity<ExcepitonBody> handleProviderException(ProviderException ex) {
        int statusCode = ex.getStatusCode();
        ExcepitonBody body = new ExcepitonBody(ex.getMessage(), statusCode);
        return ResponseEntity.status(statusCode).body(body);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ExcepitonBody> handleUnauthorizedException(UnauthorizedException ex) {
        ExcepitonBody body = new ExcepitonBody(ex.getMessage(), 401);
        return ResponseEntity.status(401).body(body);
    }
}
