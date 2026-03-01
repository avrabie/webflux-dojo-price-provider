package dev.dojo.provider.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "provider")
public record ProviderProperties(
        ProviderConfig alpha,
        ProviderConfig beta,
        ProviderConfig gamma,
        String videoUrl
) {
    public record ProviderConfig(
            int minDelayMs,
            int maxDelayMs,
            double errorRate,
            double unavailableRate
    ) {}
}
