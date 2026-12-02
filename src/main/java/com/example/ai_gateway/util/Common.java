package com.example.ai_gateway.util;

import java.security.MessageDigest;
import java.util.Base64;

public class Common {

    public static String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes());
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (Exception exception) {
            throw new RuntimeException("Error occurred while hashing the token.", exception);
        }
    }
}
