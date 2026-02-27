package com.malinghan.magateway.registry;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test for InstanceMeta.
 */
class InstanceMetaTest {

    @Test
    void testToUrl() {
        InstanceMeta instance = InstanceMeta.builder()
                .schema("http")
                .host("localhost")
                .port(8080)
                .context("/api")
                .build();

        assertThat(instance.toUrl()).isEqualTo("http://localhost:8080/api");
    }

    @Test
    void testToUrlWithDefaultSchema() {
        InstanceMeta instance = InstanceMeta.builder()
                .host("localhost")
                .port(8080)
                .context("/api")
                .build();

        assertThat(instance.toUrl()).isEqualTo("http://localhost:8080/api");
    }

    @Test
    void testToUrlWithEmptyContext() {
        InstanceMeta instance = InstanceMeta.builder()
                .schema("https")
                .host("example.com")
                .port(443)
                .build();

        assertThat(instance.toUrl()).isEqualTo("https://example.com:443");
    }

    @Test
    void testToPath() {
        InstanceMeta instance = InstanceMeta.builder()
                .host("localhost")
                .port(8080)
                .build();

        assertThat(instance.toPath()).isEqualTo("localhost:8080");
    }
}
