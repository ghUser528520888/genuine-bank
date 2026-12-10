package com.genuinebank.gateway.error;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.Disposable;

import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class GatewayErrorWebExceptionHandlerTest {

    private final GatewayErrorWebExceptionHandler handler =
            new GatewayErrorWebExceptionHandler(new GatewayErrorWriter(new ObjectMapper()));

    private String responseBody(MockServerWebExchange exchange) {
        AtomicReference<String> body = new AtomicReference<>("");
        Disposable disposable = DataBufferUtils.join(exchange.getResponse().getBody())
                .subscribe(buffer -> {
                    byte[] bytes = new byte[buffer.readableByteCount()];
                    buffer.read(bytes);
                    DataBufferUtils.release(buffer);
                    body.set(new String(bytes, StandardCharsets.UTF_8));
                });
        disposable.dispose();
        return body.get();
    }

    @Test
    void notFoundException_shouldReturn404() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("http://localhost/api/unknown").build());

        handler.handle(exchange, new NotFoundException("no route")).block();

        assertEquals(404, exchange.getResponse().getStatusCode().value());
        String body = responseBody(exchange);
        assertTrue(body.contains("NOT_FOUND"));
        assertTrue(body.contains("/api/unknown"));
    }

    @Test
    void downstreamConnectFailure_shouldReturn502() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("http://localhost/api/accounts").build());

        handler.handle(exchange, new RuntimeException("wrap", new ConnectException("Connection refused"))).block();

        assertEquals(502, exchange.getResponse().getStatusCode().value());
        String body = responseBody(exchange);
        assertTrue(body.contains("BAD_GATEWAY"));
        assertTrue(body.contains("/api/accounts"));
    }
}
