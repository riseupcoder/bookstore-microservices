package com.riseupcoder.userservice.config;

import com.riseupcoder.userservice.client.KeycloakAdminClient;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration
@ImportHttpServices(types = KeycloakAdminClient.class)
public class KeycloakClientConfig {
}
