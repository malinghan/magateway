package com.malinghan.magateway.loadbalancer;

import com.malinghan.magateway.registry.InstanceMeta;

import java.util.List;

/**
 * Load balancer interface for selecting service instances.
 * Implements different load balancing strategies.
 *
 * @author malinghan
 * @since 1.1.0
 */
public interface LoadBalancer {

    /**
     * Choose one instance from the list using load balancing strategy.
     *
     * @param instances list of available instances
     * @return selected instance, or null if list is empty
     */
    InstanceMeta choose(List<InstanceMeta> instances);

    /**
     * Get the load balancer name.
     *
     * @return load balancer name
     */
    String getName();
}
