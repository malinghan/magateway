package com.malinghan.magateway.plugin;

import com.malinghan.magateway.AbstractGatewayPlugin;
import com.malinghan.magateway.GatewayPluginChain;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

/**
 * Direct proxy plugin.
 * Supports direct forwarding to backend service or echo request body.
 */
@Slf4j
@Component("direct")
public class DirectPlugin extends AbstractGatewayPlugin {

    private final WebClient webClient;

    public DirectPlugin() {
        this.webClient = WebClient.builder().build();
    }

    @Override
    public String getName() {
        return "direct";
    }

    @Override
    protected boolean doSupport(ServerWebExchange exchange) {
        return exchange.getRequest().getPath().value()
                .startsWith(GATEWAY_PREFIX + "/direct/");
    }

    @Override
    protected Mono<Void> doHandle(ServerWebExchange exchange, GatewayPluginChain chain) {
        // Add plugin name to response header
        exchange.getResponse().getHeaders().add("ma.gw.plugin", getName());

        // Get backend parameter from query string
        String backend = exchange.getRequest().getQueryParams().getFirst("backend");

        if (backend == null || backend.isEmpty()) {
            // No backend specified, echo request body
            return echoRequestBody(exchange);
        } else {
            // Forward request to backend
            return forwardToBackend(exchange, backend);
        }
    }

    private Mono<Void> echoRequestBody(ServerWebExchange exchange) {
        return exchange.getRequest().getBody()
                .collectList()
                .flatMap(dataBuffers -> {
                    // Combine all data buffers
                    StringBuilder body = new StringBuilder();
                    dataBuffers.forEach(buffer -> {
                        byte[] bytes = new byte[buffer.readableByteCount()];
                        buffer.read(bytes);
                        body.append(new String(bytes, StandardCharsets.UTF_8));
                    });

                    log.info("[Direct Plugin] Echo request body: {}", body);

                    // Write response
                    exchange.getResponse().setStatusCode(HttpStatus.OK);
                    exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

                    DataBuffer responseBuffer = exchange.getResponse().bufferFactory()
                            .wrap(body.toString().getBytes(StandardCharsets.UTF_8));

                    return exchange.getResponse().writeWith(Mono.just(responseBuffer));
                });
    }

    private Mono<Void> forwardToBackend(ServerWebExchange exchange, String backend) {
        log.info("[Direct Plugin] Forwarding to backend: {}", backend);

        Flux<DataBuffer> requestBody = exchange.getRequest().getBody();

        return webClient.post()
                .uri(backend)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody, DataBuffer.class)
                .retrieve()
                .bodyToMono(String.class)
                .flatMap(responseBody -> {
                    log.info("[Direct Plugin] Backend response: {}", responseBody);

                    exchange.getResponse().setStatusCode(HttpStatus.OK);
                    exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

                    DataBuffer buffer = exchange.getResponse().bufferFactory()
                            .wrap(responseBody.getBytes(StandardCharsets.UTF_8));

                    return exchange.getResponse().writeWith(Mono.just(buffer));
                })
                .onErrorResume(error -> {
                    log.error("[Direct Plugin] Error forwarding to backend", error);

                    exchange.getResponse().setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
                    String errorMsg = "{\"error\":\"" + error.getMessage() + "\"}";
                    DataBuffer buffer = exchange.getResponse().bufferFactory()
                            .wrap(errorMsg.getBytes(StandardCharsets.UTF_8));

                    return exchange.getResponse().writeWith(Mono.just(buffer));
                });
    }
}
