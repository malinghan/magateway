package com.malinghan.magateway.registry;

import java.util.List;

/**
 * Registry center interface for service discovery.
 * Provides methods to fetch service instances from registry.
 *
 * @author malinghan
 * @since 1.1.0
 */
public interface RegistryCenter {

    /**
     * Fetch all service instances for a given service name.
     *
     * @param serviceName service name
     * @return list of service instances
     */
    List<InstanceMeta> fetchAll(String serviceName);

    /**
     * Check if registry center is available.
     *
     * @return true if available
     */
    boolean isAvailable();
}
