package com.riseupcoder.userservice.keycloak;

import com.riseupcoder.userservice.client.KeycloakAdminClient;
import com.riseupcoder.userservice.keycloak.dto.request.KeycloakRoleRequest;
import com.riseupcoder.userservice.keycloak.dto.response.KeycloakRoleResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KeycloakRoleServiceImpl implements KeycloakRoleService {

    @Value("${keycloak.realm}")
    private String realm;

    private final KeycloakAdminClient keycloakAdminClient;

    public KeycloakRoleServiceImpl(KeycloakAdminClient keycloakAdminClient) {
        this.keycloakAdminClient = keycloakAdminClient;
    }

    @Override
    public void assignSellerRole(String userId) {

        KeycloakRoleResponse sellerRole = keycloakAdminClient.getRealmRole(realm,
                "SELLER"
        );

        KeycloakRoleRequest roleRequest = new KeycloakRoleRequest(sellerRole.id(),
                sellerRole.name()
        );

        keycloakAdminClient.assignRealmRole(realm, userId, List.of(roleRequest));
    }
}
