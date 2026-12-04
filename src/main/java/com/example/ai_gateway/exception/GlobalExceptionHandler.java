package com.example.ai_gateway.exception;

import com.example.ai_gateway.dto.ExcepitonBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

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

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ExcepitonBody> handleInvalidRequestException(InvalidRequestException ex) {
        ExcepitonBody body = new ExcepitonBody(ex.getMessage(), 400);
        return ResponseEntity.badRequest().body(body);
    }

    // Thrown when a @Valid request body breaks a constraint such as @NotBlank
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExcepitonBody> handleValidationException(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        ExcepitonBody body = new ExcepitonBody(message, 400);
        return ResponseEntity.badRequest().body(body);
    }

    // Malformed or unreadable JSON body. This one doesn't carry a status code like the
    // ErrorResponse exceptions below, so it needs its own handler to become a 400.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ExcepitonBody> handleUnreadableBody(HttpMessageNotReadableException ex) {
        ExcepitonBody body = new ExcepitonBody("Request body is missing or is not valid JSON", 400);
        return ResponseEntity.badRequest().body(body);
    }

    // Catch-all for anything not handled above, so every error uses ExcepitonBody.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExcepitonBody> handleUnexpectedException(Exception ex) {
        // Spring's own MVC exceptions (malformed JSON, wrong HTTP method, unknown URL, ...) carry
        // their proper status code; without this check they would all become 500s.
        if (ex instanceof ErrorResponse errorResponse) {
            int statusCode = errorResponse.getStatusCode().value();
            return ResponseEntity.status(statusCode)
                    .body(new ExcepitonBody(errorResponse.getBody().getDetail(), statusCode));
        }
        // A real bug: log the full stack trace, but don't send internal details to the client.
        log.error("Unhandled exception", ex);
        return ResponseEntity.internalServerError()
                .body(new ExcepitonBody("Internal server error", 500));
    }
}
