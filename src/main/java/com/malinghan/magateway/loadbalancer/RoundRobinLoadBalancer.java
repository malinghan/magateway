package com.malinghan.magateway.loadbalancer;

import com.malinghan.magateway.registry.InstanceMeta;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Round-robin load balancer implementation.
 * Distributes requests evenly across all available instances.
 *
 * @author malinghan
 * @since 1.1.0
 */
@Slf4j
@Component("roundRobin")
public class RoundRobinLoadBalancer implements LoadBalancer {

    private final AtomicInteger counter = new AtomicInteger(0);

    @Override
    public InstanceMeta choose(List<InstanceMeta> instances) {
        if (instances == null || instances.isEmpty()) {
            log.warn("[RoundRobin] No instances available");
            return null;
        }

        if (instances.size() == 1) {
            log.debug("[RoundRobin] Only one instance available: {}", instances.get(0).toPath());
            return instances.get(0);
        }

        // Get next index using round-robin
        int index = Math.abs(counter.getAndIncrement() % instances.size());
        InstanceMeta selected = instances.get(index);

        log.debug("[RoundRobin] Selected instance {}/{}: {}",
            index + 1, instances.size(), selected.toPath());

        return selected;
    }

    @Override
    public String getName() {
        return "RoundRobin";
    }
}
