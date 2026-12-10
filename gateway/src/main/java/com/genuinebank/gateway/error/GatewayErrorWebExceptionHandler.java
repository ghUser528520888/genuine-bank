package com.genuinebank.gateway.error;

import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.concurrent.TimeoutException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GatewayErrorWebExceptionHandler implements ErrorWebExceptionHandler {

    private final GatewayErrorWriter writer;

    public GatewayErrorWebExceptionHandler(GatewayErrorWriter writer) {
        this.writer = writer;
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        if (exchange.getResponse().isCommitted()) {
            return Mono.error(ex);
        }

        int status;
        String error;
        String message;

        if (hasCause(ex, NotFoundException.class)) {
            status = HttpStatus.NOT_FOUND.value();
            error = "NOT_FOUND";
            message = "Route not found";
        } else if (isDownstreamUnavailable(ex)) {
            status = HttpStatus.BAD_GATEWAY.value();
            error = "BAD_GATEWAY";
            message = "Downstream service unavailable";
        } else if (ex instanceof ResponseStatusException) {
            ResponseStatusException responseStatusException = (ResponseStatusException) ex;
            HttpStatus httpStatus = HttpStatus.valueOf(responseStatusException.getStatusCode().value());
            status = httpStatus.value();
            error = httpStatus.getReasonPhrase().toUpperCase().replace(' ', '_');
            message = responseStatusException.getReason() != null
                    ? responseStatusException.getReason()
                    : httpStatus.getReasonPhrase();
        } else if (ex instanceof ServerWebInputException) {
            status = HttpStatus.BAD_REQUEST.value();
            error = "BAD_REQUEST";
            message = "Invalid request";
        } else {
            status = HttpStatus.INTERNAL_SERVER_ERROR.value();
            error = "INTERNAL_SERVER_ERROR";
            message = "An unexpected error occurred";
        }

        return writer.write(exchange, status, error, message);
    }

    private boolean isDownstreamUnavailable(Throwable ex) {
        for (Throwable current = ex; current != null; current = current.getCause()) {
            if (current instanceof ConnectException
                    || current instanceof UnknownHostException
                    || current instanceof SocketTimeoutException
                    || current instanceof TimeoutException) {
                return true;
            }
            String name = current.getClass().getSimpleName();
            if (name.contains("PrematureClose") || name.contains("ConnectTimeout")) {
                return true;
            }
            if (current.getCause() == current) {
                break;
            }
        }
        return false;
    }

    private boolean hasCause(Throwable ex, Class<? extends Throwable> type) {
        for (Throwable current = ex; current != null; current = current.getCause()) {
            if (type.isInstance(current)) {
                return true;
            }
            if (current.getCause() == current) {
                break;
            }
        }
        return false;
    }
}
