package com.malinghan.magateway;

import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Gateway plugin chain interface.
 * Manages the execution of plugins in a chain of responsibility pattern.
 */
public interface GatewayPluginChain {

    /**
     * Handle the request by executing the next plugin in the chain.
     *
     * @param exchange the current server exchange
     * @return a Mono that indicates when request handling is complete
     */
    Mono<Void> handle(ServerWebExchange exchange);
}
