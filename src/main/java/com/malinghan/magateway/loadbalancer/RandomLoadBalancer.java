package com.malinghan.magateway.loadbalancer;

import com.malinghan.magateway.registry.InstanceMeta;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

/**
 * Random load balancer implementation.
 * Randomly selects an instance from available instances.
 *
 * @author malinghan
 * @since 1.1.0
 */
@Slf4j
@Component("random")
public class RandomLoadBalancer implements LoadBalancer {

    private final Random random = new Random();

    @Override
    public InstanceMeta choose(List<InstanceMeta> instances) {
        if (instances == null || instances.isEmpty()) {
            log.warn("[Random] No instances available");
            return null;
        }

        if (instances.size() == 1) {
            log.debug("[Random] Only one instance available: {}", instances.get(0).toPath());
            return instances.get(0);
        }

        // Randomly select an instance
        int index = random.nextInt(instances.size());
        InstanceMeta selected = instances.get(index);

        log.debug("[Random] Selected instance {}/{}: {}",
            index + 1, instances.size(), selected.toPath());

        return selected;
    }

    @Override
    public String getName() {
        return "Random";
    }
}
