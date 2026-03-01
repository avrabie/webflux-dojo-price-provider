package dev.dojo.provider.playground;

import dev.dojo.provider.config.ProviderProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.net.URI;
import reactor.core.publisher.Flux;

@Service
public class CallAnExternalService {
    private static final Logger log = LoggerFactory.getLogger(CallAnExternalService.class);
    private final ProviderProperties properties;
    private final WebClient webClient;

    public CallAnExternalService(ProviderProperties properties) {
        this.properties = properties;
        this.webClient = WebClient.builder().build();
    }

    public Flux<DataBuffer> iaka(){
        String videoUrl = properties.videoUrl();
        if (videoUrl == null || videoUrl.isBlank()) {
            log.error("Video URL is not configured!");
            return Flux.error(new IllegalStateException("Video URL is not configured"));
        }
        log.info("Calling external service for video: {}", videoUrl);
        return webClient.get()
                .uri(URI.create(videoUrl))
                .retrieve()
                .bodyToFlux(DataBuffer.class)
                .doOnError(e -> log.error("Failed to fetch video from {}: {}", videoUrl, e.getMessage()));
    }
}
