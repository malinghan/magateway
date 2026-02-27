package com.malinghan.magateway;

import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Gateway plugin interface for routing and proxying logic.
 * Plugins are executed in a chain of responsibility pattern.
 */
public interface GatewayPlugin {

    /**
     * Get the plugin name.
     *
     * @return plugin name
     */
    String getName();

    /**
     * Check if this plugin supports the given request.
     *
     * @param exchange the current server exchange
     * @return true if this plugin can handle the request
     */
    boolean support(ServerWebExchange exchange);

    /**
     * Handle the request.
     *
     * @param exchange the current server exchange
     * @param chain the plugin chain
     * @return a Mono that indicates when request handling is complete
     */
    Mono<Void> handle(ServerWebExchange exchange, GatewayPluginChain chain);
}
