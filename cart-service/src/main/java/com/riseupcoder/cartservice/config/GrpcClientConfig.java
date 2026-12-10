package com.riseupcoder.cartservice.config;

import com.riseupcoder.catalogservice.grpc.CatalogServiceGrpc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.GrpcChannelBuilderCustomizer;
import org.springframework.grpc.client.ImportGrpcClients;
import org.springframework.grpc.client.interceptor.security.BearerTokenAuthenticationInterceptor;
import org.springframework.grpc.client.interceptor.security.ClientCredentialsTokenSupplier;
import org.springframework.grpc.client.interceptor.security.TokenRelayTokenSupplier;
import org.springframework.security.oauth2.client.*;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;

@Configuration(proxyBeanMethods = false)
@ImportGrpcClients(
        target = "catalog",
        types = CatalogServiceGrpc.CatalogServiceBlockingV2Stub.class
)
public class GrpcClientConfig {

    @Bean
    public GrpcChannelBuilderCustomizer<?> catalogAuth(
            OAuth2AuthorizedClientManager authorizedClientManager
    ) {

        BearerTokenAuthenticationInterceptor interceptor =
                new BearerTokenAuthenticationInterceptor(() -> {

                    OAuth2AuthorizeRequest authorizeRequest = OAuth2AuthorizeRequest
                            .withClientRegistrationId("catalog-service")
                            .principal("cart-service")
                            .build();

                    OAuth2AuthorizedClient authorizedClient =
                            authorizedClientManager.authorize(authorizeRequest);

                    if (authorizedClient == null)
                        throw new IllegalStateException("Unable to obtain access token for catalog-service");


                    return authorizedClient.getAccessToken().getTokenValue();
                });

        return GrpcChannelBuilderCustomizer.matching("catalog",
                builder -> builder.intercept(interceptor)
        );
    }

}