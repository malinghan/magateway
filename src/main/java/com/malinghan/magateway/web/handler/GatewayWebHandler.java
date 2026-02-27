package com.malinghan.magateway.web.handler;

import com.malinghan.magateway.DefaultGatewayPluginChain;
import com.malinghan.magateway.GatewayFilter;
import com.malinghan.magateway.GatewayPlugin;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebHandler;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Main gateway web handler.
 * Handles all requests to /gw/** path.
 */
@Slf4j
@Component("gatewayWebHandler")
@RequiredArgsConstructor
public class GatewayWebHandler implements WebHandler {

    private final List<GatewayFilter> filters;
    private final List<GatewayPlugin> plugins;

    @Override
    public Mono<Void> handle(ServerWebExchange exchange) {
        log.info("Gateway handling request: {} {}",
                exchange.getRequest().getMethod(),
                exchange.getRequest().getPath().value());

        // Execute filter chain
        return Flux.fromIterable(filters)
                .flatMap(filter -> filter.filter(exchange))
                .then(new DefaultGatewayPluginChain(plugins).handle(exchange));
    }
}
