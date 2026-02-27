package com.malinghan.magateway.loadbalancer;

import com.malinghan.magateway.registry.InstanceMeta;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test for RoundRobinLoadBalancer.
 */
class RoundRobinLoadBalancerTest {

    private final RoundRobinLoadBalancer loadBalancer = new RoundRobinLoadBalancer();

    @Test
    void testChooseWithEmptyList() {
        InstanceMeta result = loadBalancer.choose(new ArrayList<>());
        assertThat(result).isNull();
    }

    @Test
    void testChooseWithNullList() {
        InstanceMeta result = loadBalancer.choose(null);
        assertThat(result).isNull();
    }

    @Test
    void testChooseWithSingleInstance() {
        InstanceMeta instance = InstanceMeta.builder()
                .host("localhost")
                .port(8080)
                .build();

        List<InstanceMeta> instances = Arrays.asList(instance);

        InstanceMeta result = loadBalancer.choose(instances);
        assertThat(result).isEqualTo(instance);
    }

    @Test
    void testRoundRobinDistribution() {
        InstanceMeta instance1 = InstanceMeta.builder()
                .host("localhost")
                .port(8080)
                .build();

        InstanceMeta instance2 = InstanceMeta.builder()
                .host("localhost")
                .port(8081)
                .build();

        InstanceMeta instance3 = InstanceMeta.builder()
                .host("localhost")
                .port(8082)
                .build();

        List<InstanceMeta> instances = Arrays.asList(instance1, instance2, instance3);

        // Test round-robin distribution
        assertThat(loadBalancer.choose(instances)).isEqualTo(instance1);
        assertThat(loadBalancer.choose(instances)).isEqualTo(instance2);
        assertThat(loadBalancer.choose(instances)).isEqualTo(instance3);
        assertThat(loadBalancer.choose(instances)).isEqualTo(instance1);
        assertThat(loadBalancer.choose(instances)).isEqualTo(instance2);
    }

    @Test
    void testGetName() {
        assertThat(loadBalancer.getName()).isEqualTo("RoundRobin");
    }
}
