package com.malinghan.magateway;

import lombok.RequiredArgsConstructor;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Default implementation of GatewayPluginChain.
 * Executes plugins in order using chain of responsibility pattern.
 */
@RequiredArgsConstructor
public class DefaultGatewayPluginChain implements GatewayPluginChain {

    private final List<GatewayPlugin> plugins;
    private final int index;

    public DefaultGatewayPluginChain(List<GatewayPlugin> plugins) {
        this(plugins, 0);
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange) {
        if (index < plugins.size()) {
            GatewayPlugin plugin = plugins.get(index);
            DefaultGatewayPluginChain nextChain = new DefaultGatewayPluginChain(plugins, index + 1);
            return plugin.handle(exchange, nextChain);
        }
        return Mono.empty();
    }
}
