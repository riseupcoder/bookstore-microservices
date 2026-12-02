package com.riseupcoder.cartservice.config;

import com.riseupcoder.catalogservice.grpc.CatalogServiceGrpc;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.ImportGrpcClients;

@Configuration(proxyBeanMethods = false)
@ImportGrpcClients(
        target = "catalog",
        types = CatalogServiceGrpc.CatalogServiceBlockingV2Stub.class
)
public class GrpcClientConfig {
}
