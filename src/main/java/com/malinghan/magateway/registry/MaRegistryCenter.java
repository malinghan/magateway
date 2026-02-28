package com.malinghan.magateway.registry;

import com.malinghan.maregistry.client.core.RegistryClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * MaRegistry center implementation backed by maregistry-client SDK.
 *
 * @author malinghan
 * @since 1.1.0
 */
@Slf4j
@Component
public class MaRegistryCenter implements RegistryCenter {

    private final RegistryClient registryClient;

    public MaRegistryCenter(RegistryClient registryClient) {
        this.registryClient = registryClient;
    }

    @Override
    public List<InstanceMeta> fetchAll(String serviceName) {
        log.info("[MaRegistry] Fetching instances for service: {}", serviceName);
        List<com.malinghan.maregistry.client.model.InstanceMeta> instances =
                registryClient.getInstances(serviceName);

        if (instances == null || instances.isEmpty()) {
            log.warn("[MaRegistry] No instances found for service: {}", serviceName);
            return List.of();
        }

        List<InstanceMeta> result = instances.stream()
                .map(i -> InstanceMeta.builder()
                        .schema(i.getScheme())
                        .host(i.getHost())
                        .port(i.getPort())
                        .context(i.getContext() != null ? i.getContext() : "")
                        .status(true)
                        .build())
                .collect(Collectors.toList());

        log.info("[MaRegistry] Found {} instances for service: {}", result.size(), serviceName);
        return result;
    }

    @Override
    public boolean isAvailable() {
        try {
            // 尝试订阅一个探针服务来验证连通性，getInstances 内部会触发 subscribe
            registryClient.getInstances("__health_probe__");
            return true;
        } catch (Exception e) {
            log.error("[MaRegistry] Registry center is not available", e);
            return false;
        }
    }
}
