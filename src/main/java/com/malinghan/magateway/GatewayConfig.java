package com.malinghan.magateway;

import com.malinghan.magateway.web.handler.GatewayWebHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.path;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

/**
 * Gateway configuration.
 * Configures routing rules and beans.
 */
@Configuration
@RequiredArgsConstructor
public class GatewayConfig {

    private final GatewayWebHandler gatewayWebHandler;

    @Bean
    public RouterFunction<ServerResponse> gatewayRoutes() {
        return route()
                .nest(path("/gw/**"), builder -> builder
                        .GET("/**", request -> gatewayWebHandler.handle(request.exchange())
                                .then(ServerResponse.ok().build()))
                        .POST("/**", request -> gatewayWebHandler.handle(request.exchange())
                                .then(ServerResponse.ok().build()))
                        .PUT("/**", request -> gatewayWebHandler.handle(request.exchange())
                                .then(ServerResponse.ok().build()))
                        .DELETE("/**", request -> gatewayWebHandler.handle(request.exchange())
                                .then(ServerResponse.ok().build()))
                )
                .build();
    }
}
