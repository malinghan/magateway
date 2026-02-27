package com.malinghan.magateway.web.filter;

import com.malinghan.magateway.GatewayFilter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Pre-processing web filter.
 * Executes before plugin chain.
 */
@Slf4j
@Component
@Order(1)
public class GatewayWebFilter implements GatewayFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange) {
        log.info("[Pre-Filter] Request: {} {}",
                exchange.getRequest().getMethod(),
                exchange.getRequest().getPath().value());

        // Record request start time
        exchange.getAttributes().put("requestStartTime", System.currentTimeMillis());

        return Mono.empty();
    }
}
