package com.example.ai_gateway.controller;

import com.example.ai_gateway.security.AdminOnly;
import com.example.ai_gateway.service.APIKeyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/ai-gateway")
public class APIKeyController {

    private final APIKeyService apiKeyService;

    public APIKeyController(APIKeyService apiKeyService) {
        this.apiKeyService = apiKeyService;
    }

    @PostMapping("/api-keys")
    @AdminOnly
    public ResponseEntity<Map<String, Object>> createAPIKey(@RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(apiKeyService.createAPIKey(request));
    }

    @DeleteMapping("/api-keys/{token}")
    @AdminOnly
    public ResponseEntity<Void> deleteAPIKey(@PathVariable String token) {
        apiKeyService.deleteAPIKey(token);
        return ResponseEntity.noContent().build();
    }
}
