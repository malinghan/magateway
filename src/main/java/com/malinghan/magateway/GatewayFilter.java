package com.malinghan.magateway;

import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Gateway filter interface for request/response processing.
 * Filters are executed before and after plugin chain.
 */
public interface GatewayFilter {

    /**
     * Filter the request/response.
     *
     * @param exchange the current server exchange
     * @return a Mono that indicates when filter processing is complete
     */
    Mono<Void> filter(ServerWebExchange exchange);
}
