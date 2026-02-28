package com.malinghan.magateway.registry;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Service instance metadata.
 * Represents a single service instance in the registry.
 *
 * @author malinghan
 * @since 1.1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstanceMeta {

    /**
     * Service schema (http/https)
     */
    private String schema;

    /**
     * Service host
     */
    private String host;

    /**
     * Service port
     */
    private Integer port;

    /**
     * Service context path
     */
    private String context;

    /**
     * Instance status (true: online, false: offline)
     */
    private boolean status;

    /**
     * Convert to full URL string.
     *
     * @return URL string (e.g., http://localhost:8080/api)
     */
    public String toUrl() {
        String ctx = (context != null && !context.isEmpty())
            ? (context.startsWith("/") ? context : "/" + context)
            : "";
        return String.format("%s://%s:%d%s",
            schema != null ? schema : "http",
            host,
            port,
            ctx);
    }

    /**
     * Convert to path string (host:port).
     *
     * @return path string (e.g., localhost:8080)
     */
    public String toPath() {
        return String.format("%s:%d", host, port);
    }
}
