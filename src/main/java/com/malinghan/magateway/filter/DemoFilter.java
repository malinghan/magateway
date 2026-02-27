package com.malinghan.magateway.filter;

import com.malinghan.magateway.GatewayFilter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Demo filter for testing.
 * Prints request headers.
 */
@Slf4j
@Component
@Order(0)
public class DemoFilter implements GatewayFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange) {
        HttpHeaders headers = exchange.getRequest().getHeaders();
        log.info("[Demo-Filter] Request headers:");
        headers.forEach((key, value) -> log.info("  {}: {}", key, value));
        return Mono.empty();
    }
}
