package com.malinghan.magateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Abstract base class for gateway plugins.
 * Provides template method pattern for plugin implementation.
 */
@Slf4j
public abstract class AbstractGatewayPlugin implements GatewayPlugin {

    public static final String GATEWAY_PREFIX = "/gw";

    @Override
    public boolean support(ServerWebExchange exchange) {
        return doSupport(exchange);
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, GatewayPluginChain chain) {
        if (support(exchange)) {
            log.info("Plugin [{}] handling request: {}", getName(),
                    exchange.getRequest().getPath().value());
            return doHandle(exchange, chain);
        }
        return chain.handle(exchange);
    }

    /**
     * Check if this plugin supports the given request.
     * Subclasses should implement this method.
     *
     * @param exchange the current server exchange
     * @return true if this plugin can handle the request
     */
    protected abstract boolean doSupport(ServerWebExchange exchange);

    /**
     * Handle the request.
     * Subclasses should implement this method.
     *
     * @param exchange the current server exchange
     * @param chain the plugin chain
     * @return a Mono that indicates when request handling is complete
     */
    protected abstract Mono<Void> doHandle(ServerWebExchange exchange, GatewayPluginChain chain);
}
