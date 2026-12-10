package com.genuinebank.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.genuinebank.common.security.JwtUtil;
import com.genuinebank.gateway.error.GatewayErrorWriter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.core.Disposable;
import org.springframework.core.io.buffer.DataBufferUtils;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtValidationFilterTest {

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private GatewayFilterChain chain;

    private JwtValidationFilter filter;

    @BeforeEach
    void setUp() {
        filter = new JwtValidationFilter(jwtUtil, new GatewayErrorWriter(new ObjectMapper()));
        when(chain.filter(any(ServerWebExchange.class))).thenReturn(Mono.empty());
    }

    private MockServerWebExchange exchange(HttpMethod method, String uri, String authHeader) {
        MockServerHttpRequest.BodyBuilder builder = MockServerHttpRequest.method(method, uri);
        if (authHeader != null) {
            builder.header(HttpHeaders.AUTHORIZATION, authHeader);
        }
        MockServerWebExchange exchange = MockServerWebExchange.from(builder.build());
        exchange.getAttributes().put(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR, mock(Route.class));
        return exchange;
    }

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
    void publicLoginPath_shouldPassThroughWithoutToken() {
        MockServerWebExchange exchange = exchange(HttpMethod.POST, "http://localhost/api/auth/login", null);

        filter.filter(exchange, chain).block();

        verify(chain, times(1)).filter(any(ServerWebExchange.class));
        assertNull(exchange.getResponse().getStatusCode());
    }

    @Test
    void protectedPathWithoutToken_shouldReturn401() {
        MockServerWebExchange exchange = exchange(HttpMethod.GET, "http://localhost/api/accounts", null);

        filter.filter(exchange, chain).block();

        verify(chain, never()).filter(any(ServerWebExchange.class));
        assertEquals(401, exchange.getResponse().getStatusCode().value());
        assertTrue(responseBody(exchange).contains("UNAUTHORIZED"));
    }

    @Test
    void protectedPathWithInvalidToken_shouldReturn401() {
        when(jwtUtil.extractUsername("bad-token")).thenThrow(new RuntimeException("invalid"));
        MockServerWebExchange exchange = exchange(HttpMethod.GET, "http://localhost/api/accounts", "Bearer bad-token");

        filter.filter(exchange, chain).block();

        verify(chain, never()).filter(any(ServerWebExchange.class));
        assertEquals(401, exchange.getResponse().getStatusCode().value());
    }

    @Test
    void protectedPathWithValidToken_shouldPassAndMutateHeaders() {
        when(jwtUtil.extractUsername("good-token")).thenReturn("alice");
        when(jwtUtil.extractRole("good-token")).thenReturn("CUSTOMER");
        when(jwtUtil.isTokenValid("good-token", "alice")).thenReturn(true);
        MockServerWebExchange exchange = exchange(HttpMethod.GET, "http://localhost/api/accounts", "Bearer good-token");

        filter.filter(exchange, chain).block();

        ArgumentCaptor<ServerWebExchange> captor = ArgumentCaptor.forClass(ServerWebExchange.class);
        verify(chain, times(1)).filter(captor.capture());
        assertEquals("alice", captor.getValue().getRequest().getHeaders().getFirst("X-Username"));
        assertEquals("CUSTOMER", captor.getValue().getRequest().getHeaders().getFirst("X-Role"));
        assertNull(exchange.getResponse().getStatusCode());
    }
}
