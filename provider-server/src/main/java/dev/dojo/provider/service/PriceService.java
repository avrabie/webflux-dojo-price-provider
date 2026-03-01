package dev.dojo.provider.service;

import dev.dojo.provider.config.ProviderProperties;
import dev.dojo.provider.model.PriceResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;
import java.util.Random;

@Service
public class PriceService {

    private static final Logger log = LoggerFactory.getLogger(PriceService.class);

    // Ground truth prices — what the stock is "really" worth
    private static final Map<String, Double> BASE_PRICES = Map.of(
            "AAPL",  190.00,
            "GOOGL", 140.00,
            "MSFT",  380.00,
            "AMZN",  185.00,
            "TSLA",  250.00,
            "NVDA",  850.00,
            "META",  480.00,
            "NFLX",  600.00,
            "UBS", 40.00
    );

    private final ProviderProperties properties;
    private final Random random = new Random();

    public PriceService(ProviderProperties properties) {
        this.properties = properties;
    }

    /**
     * Alpha: fast but unreliable.
     * 10% of the time returns a corrupted price (±50% off), otherwise ±2% noise.
     */
    public Mono<PriceResponse> alphaPrice(String ticker) {
        return Mono.defer(() -> {
            var cfg = properties.alpha();
            if (cfg == null) {
                log.error("Provider properties for ALPHA are null! properties={}", properties);
                return Mono.error(new RuntimeException("ALPHA provider configuration is missing"));
            }
            var delay = randomDelay(cfg.minDelayMs(), cfg.maxDelayMs());
            var base = basePrice(ticker);

            double price = random.nextDouble() < cfg.errorRate()
                    ? base * (0.5 + random.nextDouble())        // corrupted: ±50% off
                    : base * (0.98 + random.nextDouble() * 0.04); // normal: ±2% noise

            log.info("[ALPHA] {} → {} (delay: {}ms)", ticker, round(price), delay.toMillis());

            return Mono.just(new PriceResponse(ticker, "ALPHA", round(price)))
                       .delayElement(delay);
        });
    }

    /**
     * Beta: slow but always correct.
     * Always returns a price within ±2% of ground truth.
     */
    public Mono<PriceResponse> betaPrice(String ticker) {
        return Mono.defer(() -> {
            var cfg = properties.beta();
            if (cfg == null) {
                log.error("Provider properties for BETA are null! properties={}", properties);
                return Mono.error(new RuntimeException("BETA provider configuration is missing"));
            }
            var delay = randomDelay(cfg.minDelayMs(), cfg.maxDelayMs());
            var base = basePrice(ticker);

            double price = base * (0.98 + random.nextDouble() * 0.04);

            log.info("[BETA]  {} → {} (delay: {}ms)", ticker, round(price), delay.toMillis());

            return Mono.just(new PriceResponse(ticker, "BETA", round(price)))
                       .delayElement(delay);
        });
    }

    /**
     * Gamma: medium speed, randomly unavailable.
     * 20% of the time returns HTTP 503 after its full latency window.
     */
    public Mono<PriceResponse> gammaPrice(String ticker) {
        return Mono.defer(() -> {
            var cfg = properties.gamma();
            if (cfg == null) {
                log.error("Provider properties for GAMMA are null! properties={}", properties);
                return Mono.error(new RuntimeException("GAMMA provider configuration is missing"));
            }
            var delay = randomDelay(cfg.minDelayMs(), cfg.maxDelayMs());

            if (random.nextDouble() < cfg.unavailableRate()) {
                log.warn("[GAMMA] {} → 503 SERVICE_UNAVAILABLE (delay: {}ms)", ticker, delay.toMillis());
                return Mono.delay(delay)
                           .flatMap(ignored -> Mono.<PriceResponse>error(
                                   new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                                           "GAMMA provider temporarily unavailable")));
            }

            var base = basePrice(ticker);
            double price = base * (0.98 + random.nextDouble() * 0.04);

            log.info("[GAMMA] {} → {} (delay: {}ms)", ticker, round(price), delay.toMillis());

            return Mono.just(new PriceResponse(ticker, "GAMMA", round(price)))
                       .delayElement(delay);
        });
    }

    private double basePrice(String ticker) {
        return BASE_PRICES.getOrDefault(ticker.toUpperCase(), 100.0);
    }

    private Duration randomDelay(int min, int max) {
        return Duration.ofMillis(min + random.nextInt(max - min + 1));
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
