package dev.dojo.provider.handler;

import dev.dojo.provider.playground.CallAnExternalService;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class HelloHandler {
    private final CallAnExternalService callAnExternalService;

    public HelloHandler(CallAnExternalService callAnExternalService) {
        this.callAnExternalService = callAnExternalService;
    }

    public Mono<ServerResponse> handleHello(ServerRequest serverRequest) {
        Flux<DataBuffer> iaka = callAnExternalService.iaka();
        return ServerResponse.ok()
                .contentType(MediaType.parseMediaType("video/mp4"))
                .body(iaka, DataBuffer.class);
    }
}
