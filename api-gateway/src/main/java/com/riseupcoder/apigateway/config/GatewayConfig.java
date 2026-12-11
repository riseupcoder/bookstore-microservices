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

                        .path("/books/**", "/offers/**")

                        .filters(f -> f
                                .rewritePath("/(?<segment>.*)",
                                        "/api/v1/${segment}"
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

                .route("user-service", r -> r
                        .path("/users/**", "/sellers/**")

                        .filters(f -> f
                                .rewritePath("/(?<segment>.*)",
                                        "/api/v1/${segment}"
                                )
                        )
                        .uri("http://localhost:8083")
                )

                .build();
    }
}
