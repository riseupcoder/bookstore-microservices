package com.riseupcoder.userservice.client;

import com.riseupcoder.userservice.keycloak.dto.request.KeycloakRoleRequest;
import com.riseupcoder.userservice.keycloak.dto.response.KeycloakRoleResponse;
import org.springframework.security.oauth2.client.annotation.ClientRegistrationId;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.List;

@HttpExchange("/admin/realms/{realm}")
@ClientRegistrationId("keycloak-admin")
public interface KeycloakAdminClient {

    @GetExchange("/roles/{roleName}")
    KeycloakRoleResponse getRealmRole(
            @PathVariable String realm,
            @PathVariable String roleName
    );

    @PostExchange("/users/{userId}/role-mappings/realm")
    void assignRealmRole(
            @PathVariable String realm,
            @PathVariable String userId,
            @RequestBody List<KeycloakRoleRequest> roles
    );
}
