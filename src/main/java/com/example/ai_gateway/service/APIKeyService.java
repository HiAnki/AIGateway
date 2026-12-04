package com.example.ai_gateway.service;

import com.example.ai_gateway.domains.ApiKey;
import com.example.ai_gateway.exception.InvalidRequestException;
import com.example.ai_gateway.repository.ApiKeyRepository;
import com.example.ai_gateway.util.Common;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

@Service
public class APIKeyService {

    private final ApiKeyRepository repository;

    public APIKeyService(ApiKeyRepository repository) {
        this.repository = repository;
    }

    public Map<String, Object> createAPIKey(Map<String, Object> request) {
        validateMandatoryFields(request);
        Long expDuration = validateAndGetExpirationDuration(request);
        Instant now = Instant.now();

        ApiKey apiKey = new ApiKey();
        apiKey.appName = request.get("appName").toString();
        apiKey.createdAt = now;
        apiKey.expiresAt = expDuration != null ? now.plusSeconds(expDuration) : null;
        apiKey.status = "active";
        String token = generateToken();
        apiKey.tokenHash = Common.hashToken(token);

        repository.save(apiKey);

        return Map.of("apiKey", token, "message", "Copy this API key now. It will not be shown again.");
    }

    private String generateToken() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[32];
        random.nextBytes(salt);
        return "gw_" + Base64.getUrlEncoder().withoutPadding().encodeToString(salt);
    }

    // Returns the expiry duration in seconds, or null if the key should never expire
    private Long validateAndGetExpirationDuration(Map<String, Object> request) {
        if (!request.containsKey("expiryDuration")) {
            return null;
        }
        long expiryDurationLong;
        try {
            expiryDurationLong = Long.parseLong(request.get("expiryDuration").toString());
        } catch (NumberFormatException e) {
            throw new InvalidRequestException("Invalid expiryDuration. Use a whole number of seconds.");
        }
        if (expiryDurationLong <= 0) {
            throw new InvalidRequestException("expiryDuration must be a positive number of seconds.");
        }
        return expiryDurationLong;
    }

    private void validateMandatoryFields(Map<String, Object> request) {
        if (request.get("appName") == null || request.get("appName").toString().isBlank()) {
            throw new InvalidRequestException("Missing mandatory field: appName is required.");
        }
    }

    public void deleteAPIKey(String token) {
        String tokenHash = Common.hashToken(token);
        ApiKey key = repository.findByTokenHash(tokenHash);
        if (key != null) {
            repository.delete(key);
        }
    }
}
