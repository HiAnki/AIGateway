package com.example.ai_gateway.service;

import com.example.ai_gateway.domains.ApiKey;
import com.example.ai_gateway.repository.ApiKeyRepository;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.SecureRandom;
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

        ApiKey apiKey = new ApiKey();
        apiKey.appName = request.get("appName").toString();
        apiKey.expiryDurationInSeconds = expDuration;
        apiKey.createdAt = java.time.Instant.now();
        apiKey.status = "active";
        String token = generateToken();
        apiKey.tokenHash = hashToken(token);

        repository.save(apiKey);

        return Map.of("apiKey", token, "message", "Copy this API key now. It will not be shown again.");
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes());
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (Exception exception) {
            throw new RuntimeException("Error occurred while hashing the token.", exception);
        }
    }

    private String generateToken() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[32];
        random.nextBytes(salt);
        return "gw_" + Base64.getUrlEncoder().withoutPadding().encodeToString(salt);
    }

    private Long validateAndGetExpirationDuration(Map<String, Object> request) {
        if (request.containsKey("expiryDuration")) {
            String expiryDuration = request.get("expiryDuration").toString();
            try {
                long expiryDurationLong = Long.parseLong(expiryDuration);
                if (expiryDurationLong <= 0) {
                    throw new IllegalArgumentException("expiryDuration must be a positive number.");
                }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid expiry duration format. Use a number followed by 's', 'm', 'h', or 'd'.");
            }
        }
        return null;
    }

    private void validateMandatoryFields(Map<String, Object> request) {
        if (!request.containsKey("appName")) {
            throw new IllegalArgumentException("Missing mandatory fields: appName and userId are required.");
        }
    }

    public void deleteAPIKey(String token) {
        String tokenHash = hashToken(token);
        ApiKey key = repository.findByTokenHash(tokenHash);
        if (key != null) {
            repository.delete(key);
        }
    }
}
