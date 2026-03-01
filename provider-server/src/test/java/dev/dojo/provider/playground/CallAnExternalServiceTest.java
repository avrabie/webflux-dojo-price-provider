package dev.dojo.provider.playground;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.buffer.DataBuffer;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

@SpringBootTest(properties = "provider.video-url=https://www.w3schools.com/html/mov_bbb.mp4")
public class CallAnExternalServiceTest {

    @Autowired
    private CallAnExternalService callAnExternalService;

    @Test
    public void testIaka() {
        Flux<DataBuffer> result = callAnExternalService.iaka();
        
        StepVerifier.create(result)
                .expectNextCount(1)
                .thenCancel()
                .verify();
    }
}
