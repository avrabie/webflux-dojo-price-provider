package dev.dojo.provider.handler;

import dev.dojo.provider.service.PriceService;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
public class PriceHandler {

    private final PriceService priceService;

    public PriceHandler(PriceService priceService) {
        this.priceService = priceService;
    }

    public Mono<ServerResponse> getAlphaPrice(ServerRequest request) {
        String ticker = request.pathVariable("ticker");
        return priceService.alphaPrice(ticker)
                .flatMap(price -> ServerResponse.ok().bodyValue(price));
    }

    public Mono<ServerResponse> getBetaPrice(ServerRequest request) {
        String ticker = request.pathVariable("ticker");
        return priceService.betaPrice(ticker)
                .flatMap(price -> ServerResponse.ok().bodyValue(price));
    }

    public Mono<ServerResponse> getGammaPrice(ServerRequest request) {
        String ticker = request.pathVariable("ticker");
        return priceService.gammaPrice(ticker)
                .flatMap(price -> ServerResponse.ok().bodyValue(price));
    }
}
