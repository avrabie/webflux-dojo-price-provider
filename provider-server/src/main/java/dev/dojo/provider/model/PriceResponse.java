package dev.dojo.provider.model;

import java.time.Instant;

public record PriceResponse(
        String ticker,
        String provider,
        double price,
        Instant timestamp
) {
    public PriceResponse(String ticker, String provider, double price) {
        this(ticker, provider, price, Instant.now());
    }
}
