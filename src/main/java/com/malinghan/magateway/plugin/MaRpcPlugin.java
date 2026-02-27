package com.malinghan.magateway.plugin;

import com.malinghan.magateway.AbstractGatewayPlugin;
import com.malinghan.magateway.GatewayPluginChain;
import com.malinghan.magateway.loadbalancer.LoadBalancer;
import com.malinghan.magateway.registry.InstanceMeta;
import com.malinghan.magateway.registry.RegistryCenter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * MaRpc plugin for RPC service invocation.
 * Integrates with service discovery and load balancing.
 *
 * @author malinghan
 * @since 1.1.0
 */
@Slf4j
@Component("marpc")
public class MaRpcPlugin extends AbstractGatewayPlugin {

    private final RegistryCenter registryCenter;
    private final LoadBalancer loadBalancer;
    private final WebClient webClient;

    public MaRpcPlugin(RegistryCenter registryCenter,
                       @Qualifier("roundRobin") LoadBalancer loadBalancer) {
        this.registryCenter = registryCenter;
        this.loadBalancer = loadBalancer;
        this.webClient = WebClient.builder().build();
    }

    @Override
    public String getName() {
        return "marpc";
    }

    @Override
    protected boolean doSupport(ServerWebExchange exchange) {
        return exchange.getRequest().getPath().value()
                .startsWith(GATEWAY_PREFIX + "/marpc/");
    }

    @Override
    protected Mono<Void> doHandle(ServerWebExchange exchange, GatewayPluginChain chain) {
        // Add plugin name to response header
        exchange.getResponse().getHeaders().add("ma.gw.plugin", getName());

        // Extract service name from path
        String path = exchange.getRequest().getPath().value();
        String prefix = GATEWAY_PREFIX + "/marpc/";
        String serviceName = path.substring(prefix.length());

        log.info("[MaRpc Plugin] Handling request for service: {}", serviceName);

        // Fetch service instances from registry
        List<InstanceMeta> instances = registryCenter.fetchAll(serviceName);

        if (instances == null || instances.isEmpty()) {
            log.error("[MaRpc Plugin] No instances found for service: {}", serviceName);
            return writeErrorResponse(exchange,
                "Service not found: " + serviceName,
                HttpStatus.SERVICE_UNAVAILABLE);
        }

        // Use load balancer to select an instance
        InstanceMeta instance = loadBalancer.choose(instances);

        if (instance == null) {
            log.error("[MaRpc Plugin] Load balancer returned null for service: {}", serviceName);
            return writeErrorResponse(exchange,
                "No available instance for service: " + serviceName,
                HttpStatus.SERVICE_UNAVAILABLE);
        }

        log.info("[MaRpc Plugin] Selected instance: {} (LoadBalancer: {})",
            instance.toPath(), loadBalancer.getName());

        // Forward request to selected instance
        return forwardToInstance(exchange, instance);
    }

    private Mono<Void> forwardToInstance(ServerWebExchange exchange, InstanceMeta instance) {
        String url = instance.toUrl();
        log.info("[MaRpc Plugin] Forwarding request to: {}", url);

        Flux<DataBuffer> requestBody = exchange.getRequest().getBody();

        return webClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody, DataBuffer.class)
                .retrieve()
                .bodyToMono(String.class)
                .flatMap(responseBody -> {
                    log.info("[MaRpc Plugin] Received response from: {}", instance.toPath());

                    exchange.getResponse().setStatusCode(HttpStatus.OK);
                    exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

                    DataBuffer buffer = exchange.getResponse().bufferFactory()
                            .wrap(responseBody.getBytes(StandardCharsets.UTF_8));

                    return exchange.getResponse().writeWith(Mono.just(buffer));
                })
                .onErrorResume(error -> {
                    log.error("[MaRpc Plugin] Error forwarding to instance: " + instance.toPath(), error);
                    return writeErrorResponse(exchange,
                        "Error calling service: " + error.getMessage(),
                        HttpStatus.INTERNAL_SERVER_ERROR);
                });
    }

    private Mono<Void> writeErrorResponse(ServerWebExchange exchange,
                                          String message,
                                          HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        String errorJson = String.format("{\"error\":\"%s\",\"status\":%d}",
            message, status.value());

        DataBuffer buffer = exchange.getResponse().bufferFactory()
                .wrap(errorJson.getBytes(StandardCharsets.UTF_8));

        return exchange.getResponse().writeWith(Mono.just(buffer));
    }
}
