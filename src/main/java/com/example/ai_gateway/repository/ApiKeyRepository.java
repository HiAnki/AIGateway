package com.example.ai_gateway.repository;

import com.example.ai_gateway.domains.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {
    ApiKey findByTokenHash(String tokenHash);

    boolean existsByTokenHashAndStatus(String keyHash, String active);
}
