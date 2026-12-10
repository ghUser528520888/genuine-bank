package com.genuinebank.gateway.filter;

import com.genuinebank.common.security.JwtUtil;
import com.genuinebank.gateway.error.GatewayErrorWriter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.server.ServerWebExchange;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

import java.util.Set;

@Component
public class JwtValidationFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(JwtValidationFilter.class);

    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/api/auth/login",
            "/api/auth/register"
    );

    private final JwtUtil jwtUtil;
    private final GatewayErrorWriter errorWriter;

    public JwtValidationFilter(JwtUtil jwtUtil, GatewayErrorWriter errorWriter) {
        this.jwtUtil = jwtUtil;
        this.errorWriter = errorWriter;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        Route route = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);
        if (route == null) {
            return chain.filter(exchange);
        }

        ServerHttpRequest request = exchange.getRequest();
        log.info("Gateway request: {} {}", request.getMethod(), request.getPath().value());

        if (request.getMethod() == HttpMethod.OPTIONS) {
            log.debug("OPTIONS preflight, skipping auth");
            return chain.filter(exchange);
        }

        if (isPublicPath(request.getPath().value())) {
            log.debug("Public path, skipping auth");
            return chain.filter(exchange);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Missing or invalid Authorization header");
            return errorWriter.write(exchange, 401, "UNAUTHORIZED", "Missing or invalid Authorization header");
        }

        String token = authHeader.substring(7).trim();
        if (token.isEmpty()) {
            log.warn("Empty token");
            return errorWriter.write(exchange, 401, "UNAUTHORIZED", "Missing or invalid Authorization header");
        }

        try {
            String username = jwtUtil.extractUsername(token);
            String role = jwtUtil.extractRole(token);
            log.info("Token valid for user: {}, role: {}", username, role);

            if (username == null || !jwtUtil.isTokenValid(token, username)) {
                log.warn("Invalid or expired token for user: {}", username);
                return errorWriter.write(exchange, 401, "UNAUTHORIZED", "Invalid or expired token");
            }

            ServerHttpRequest mutatedRequest = request.mutate()
                    .header("X-Username", username)
                    .header("X-Role", role != null ? role : "")
                    .build();

            return chain.filter(exchange.mutate().request(mutatedRequest).build());
        } catch (Exception e) {
            log.error("JWT validation failed: {}", e.getMessage());
            return errorWriter.write(exchange, 401, "UNAUTHORIZED", "Invalid or expired token");
        }
    }

    private boolean isPublicPath(String path) {
        String normalized = path.length() > 1 && path.endsWith("/")
                ? path.substring(0, path.length() - 1)
                : path;
        return PUBLIC_PATHS.contains(normalized);
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
