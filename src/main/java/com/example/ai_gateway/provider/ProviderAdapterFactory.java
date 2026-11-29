package com.example.ai_gateway.provider;

import com.example.ai_gateway.exception.UnsupportedModelException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProviderAdapterFactory {

    List<providerAdapter> adapters;

    ProviderAdapterFactory (List<providerAdapter> adapters) {
        this.adapters = adapters;
    }

    public providerAdapter getProviderAdapter(String model) {
        return adapters.stream().filter(adapter -> adapter.supports(model))
                .findFirst()
                .orElseThrow(() -> new UnsupportedModelException("Model " + model + " is not supported"));
    }
}
