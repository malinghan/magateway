package com.malinghan.magateway.registry;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * MaRegistry center implementation.
 * Connects to MaRegistry server for service discovery.
 *
 * @author malinghan
 * @since 1.1.0
 */
@Slf4j
@Component
public class MaRegistryCenter implements RegistryCenter {

    @Value("${maregistry.servers:http://localhost:8484}")
    private String registryServers;

    private final WebClient webClient;

    public MaRegistryCenter() {
        this.webClient = WebClient.builder().build();
    }

    @Override
    public List<InstanceMeta> fetchAll(String serviceName) {
        try {
            log.info("[MaRegistry] Fetching instances for service: {}", serviceName);

            // Call registry API to get service instances
            String url = registryServers + "/services/" + serviceName;

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> instances = (List<Map<String, Object>>) (List<?>) webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToFlux(Map.class)
                    .collectList()
                    .block();

            if (instances == null || instances.isEmpty()) {
                log.warn("[MaRegistry] No instances found for service: {}", serviceName);
                return new ArrayList<>();
            }

            List<InstanceMeta> result = new ArrayList<>();
            for (Map<String, Object> instance : instances) {
                InstanceMeta meta = InstanceMeta.builder()
                        .schema((String) instance.getOrDefault("schema", "http"))
                        .host((String) instance.get("host"))
                        .port((Integer) instance.get("port"))
                        .context((String) instance.getOrDefault("context", ""))
                        .status((Boolean) instance.getOrDefault("status", true))
                        .build();
                result.add(meta);
            }

            log.info("[MaRegistry] Found {} instances for service: {}", result.size(), serviceName);
            return result;

        } catch (Exception e) {
            log.error("[MaRegistry] Error fetching instances for service: " + serviceName, e);
            return new ArrayList<>();
        }
    }

    @Override
    public boolean isAvailable() {
        try {
            String healthUrl = registryServers + "/health";
            String response = webClient.get()
                    .uri(healthUrl)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            return response != null;
        } catch (Exception e) {
            log.error("[MaRegistry] Registry center is not available", e);
            return false;
        }
    }
}
