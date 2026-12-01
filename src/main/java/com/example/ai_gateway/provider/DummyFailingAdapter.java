package com.example.ai_gateway.provider;

import com.example.ai_gateway.dto.ChatRequest;
import com.example.ai_gateway.dto.ChatResponse;
import com.example.ai_gateway.exception.AIClientException;
import com.example.ai_gateway.exception.ProviderException;
import org.springframework.context.annotation.Profile;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Test-only provider that always fails, used to check the gateway's error handling end to end.
 * Send one of these model names to /ai-gateway/chat:
 *   dummy-fail  -> AIClientException, as if the upstream provider returned an error
 *   dummy-crash -> unexpected RuntimeException, to check what an unhandled error returns
 * Disabled when the "prod" profile is active.
 */
@Component
@Profile("!prod")
public class DummyFailingAdapter implements providerAdapter {

    private static final String FAIL_MODEL = "dummy-fail";
    private static final String CRASH_MODEL = "dummy-crash";
    private static final List<String> SUPPORTED_MODELS = List.of(FAIL_MODEL, CRASH_MODEL);

    @Retryable(includes = ProviderException.class, maxRetries = 2, delay = 500, multiplier = 2)
    @Override
    public ChatResponse chat(ChatRequest request) {
        if (CRASH_MODEL.equals(request.model())) {
            throw new ProviderException("Dummy adapter crashed on purpose", 500);
        }
        throw new AIClientException("Dummy adapter failed on purpose");
    }

    @Override
    public boolean supports(String model) {
        return SUPPORTED_MODELS.contains(model);
    }
}
