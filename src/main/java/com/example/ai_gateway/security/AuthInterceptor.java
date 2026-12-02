package com.example.ai_gateway.security;

import com.example.ai_gateway.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final String masterKey;

    public AuthInterceptor(@Value("${gateway.master.key}") String masterKey) {
        this.masterKey = masterKey;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            AdminOnly adminOnly = handlerMethod.getMethodAnnotation(AdminOnly.class);
            if (adminOnly != null) {
                String providedKey = request.getHeader("Authorization");
                if (providedKey != null && providedKey.startsWith("Bearer ")) {
                    providedKey = providedKey.substring(7);
                }
                if (!masterKey.equals(providedKey)) {
                    throw new UnauthorizedException("Unauthorized: invalid token");
                }
            }
        }
        return true;
    }

}
