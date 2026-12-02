package com.example.ai_gateway.security;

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

@Component
public class AuthInterceptor implements HandlerInterceptor {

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
            Secured secured = handlerMethod.getMethodAnnotation(Secured.class);
            if (adminOnly != null) {
                String providedKey = request.getHeader("Authorization");
                if (providedKey != null && providedKey.startsWith("Bearer ")) {
                    providedKey = providedKey.substring(7);
                }
                if (!isMasterKey(providedKey)) {
                    throw new UnauthorizedException("Unauthorized: invalid token");
                }
            } else if (secured != null) {
                String providedKey = request.getHeader("Authorization");
                if (providedKey != null && providedKey.startsWith("Bearer ")) {
                    providedKey = providedKey.substring(7);
                }
                if (providedKey == null) {
                    throw new UnauthorizedException("Unauthorized: missing token");
                }
               return matchAPIKey(providedKey);
            }
        }
        return true;
    }

    private boolean matchAPIKey(String providedKey) {
        String keyHash = Common.hashToken(providedKey);
        if (apiKeyRepository.existsByTokenHashAndStatus(keyHash, "active")) {
            return true;
        } else {
            throw new UnauthorizedException("Unauthorized: invalid token");
        }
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
