package com.malinghan.magateway.web.filter;

import com.malinghan.magateway.GatewayFilter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Post-processing web filter.
 * Executes after plugin chain.
 */
@Slf4j
@Component
@Order(100)
public class GatewayPostWebFilter implements GatewayFilter {

    private static final String VERSION = "1.0.0";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange) {
        return Mono.fromRunnable(() -> {
            // Add custom response headers
            exchange.getResponse().getHeaders().add("ma.gw.version", VERSION);

            // Calculate request processing time
            Long startTime = exchange.getAttribute("requestStartTime");
            if (startTime != null) {
                long duration = System.currentTimeMillis() - startTime;
                log.info("[Post-Filter] Request processed in {}ms", duration);
            }
        });
    }
}
