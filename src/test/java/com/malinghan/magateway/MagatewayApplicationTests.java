package com.malinghan.magateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class MagatewayApplicationTests {

    @Autowired
    private ApplicationContext context;

    @Test
    void contextLoads() {
        assertThat(context).isNotNull();
    }

    @Test
    void testGatewayFiltersExist() {
        assertThat(context.getBeansOfType(GatewayFilter.class)).isNotEmpty();
        assertThat(context.getBeansOfType(GatewayFilter.class).size()).isGreaterThanOrEqualTo(3);
    }

    @Test
    void testGatewayPluginsExist() {
        assertThat(context.getBeansOfType(GatewayPlugin.class)).isNotEmpty();
        assertThat(context.getBeansOfType(GatewayPlugin.class)).containsKey("direct");
    }

    @Test
    void testGatewayWebHandlerExists() {
        assertThat(context.containsBean("gatewayWebHandler")).isTrue();
    }
}
