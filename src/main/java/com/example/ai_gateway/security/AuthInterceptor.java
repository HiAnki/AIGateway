package com.example.ai_gateway.security;

import com.example.ai_gateway.domains.ApiKey;
import com.example.ai_gateway.exception.UnauthorizedException;
import com.example.ai_gateway.repository.ApiKeyRepository;
import com.example.ai_gateway.util.Common;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    // Request attribute holding the id of the authenticated app key, e.g. request.getAttribute(AuthInterceptor.API_KEY_ID_ATTRIBUTE)
    public static final String API_KEY_ID_ATTRIBUTE = "apiKeyId";

    private final String masterKey;
    private final ApiKeyRepository apiKeyRepository;

    public AuthInterceptor(@Value("${gateway.master.key}") String masterKey, ApiKeyRepository apiKeyRepository) {
        this.apiKeyRepository = apiKeyRepository;
        if (masterKey == null || masterKey.isEmpty()) {
            throw new IllegalArgumentException("Master key must be provided in application properties.");
        }
        this.masterKey = masterKey;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            AdminOnly adminOnly = handlerMethod.getMethodAnnotation(AdminOnly.class);
            AppKeyRequired appKeyRequired = handlerMethod.getMethodAnnotation(AppKeyRequired.class);
            if (adminOnly != null) {
                String providedKey = request.getHeader("Authorization");
                if (providedKey != null && providedKey.startsWith("Bearer ")) {
                    providedKey = providedKey.substring(7);
                }
                if (!isMasterKey(providedKey)) {
                    throw new UnauthorizedException("Unauthorized: invalid token");
                }
            } else if (appKeyRequired != null) {
                String providedKey = request.getHeader("Authorization");
                if (providedKey != null && providedKey.startsWith("Bearer ")) {
                    providedKey = providedKey.substring(7);
                }
                if (providedKey == null) {
                    throw new UnauthorizedException("Unauthorized: missing token");
                }
                authenticateAppKey(providedKey, request);
            }
        }
        return true;
    }

    // Looks the key up by its hash, rejects unknown, inactive or expired keys, and records
    // which key made the call so later code (rate limits, usage tracking) can read it.
    private void authenticateAppKey(String providedKey, HttpServletRequest request) {
        ApiKey apiKey = apiKeyRepository.findByTokenHash(Common.hashToken(providedKey));
        if (apiKey == null || !"active".equals(apiKey.status)) {
            throw new UnauthorizedException("Unauthorized: invalid token");
        }
        if (apiKey.isExpired(Instant.now())) {
            throw new UnauthorizedException("Unauthorized: token has expired");
        }
        request.setAttribute(API_KEY_ID_ATTRIBUTE, apiKey.id);
    }

    // Constant-time comparison: String.equals stops at the first differing character,
    // which lets an attacker learn the key one character at a time from response timings.
    private boolean isMasterKey(String providedKey) {
        if (providedKey == null) {
            return false;
        }
        return MessageDigest.isEqual(
                masterKey.getBytes(StandardCharsets.UTF_8),
                providedKey.getBytes(StandardCharsets.UTF_8));
    }

}
