package dev.dojo.provider.router;

import dev.dojo.provider.handler.PriceHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class PriceRouter {

    @Bean
    public RouterFunction<ServerResponse> priceRoutes(PriceHandler priceHandler) {
        return route(GET("/provider/alpha/price/{ticker}"), priceHandler::getAlphaPrice)
                .andRoute(GET("/provider/beta/price/{ticker}"), priceHandler::getBetaPrice)
                .andRoute(GET("/provider/gamma/price/{ticker}"), priceHandler::getGammaPrice);
    }
}
