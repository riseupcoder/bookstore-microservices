package com.riseupcoder.apigateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {

        return builder.routes()
                .route("catalog-service", r -> r

                        .path("/books/**")

                        .filters(f -> f
                                .rewritePath("/books(?<segment>/?.*)",
                                        "/api/v1/books${segment}"
                                )
                        )

                        .uri("http://localhost:8081")
                )

                .route("cart-service", r -> r
                        .path("/cart/**")

                        .filters(f -> f

                                .rewritePath("/cart(?<segment>/?.*)",
                                        "/api/v1/cart${segment}"
                                )

                        )

                        .uri("http://localhost:8082")
                )

                .build();
    }
}
