package com.iam.identityservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iam.identityservice.client.UserServiceClient;
import com.iam.identityservice.config.KeycloakConfig;
import com.iam.identityservice.dto.CreateUserRequest;
import com.iam.identityservice.dto.CreateUserResponse;
import com.iam.identityservice.entity.OutboxEvent;
import com.iam.identityservice.event.UserCreatedEvent;
import com.iam.identityservice.event.UserRoleUpdatedEvent;
import com.iam.identityservice.event.UserStatusUpdatedEvent;
import com.iam.identityservice.mapper.UserMapper;
import com.iam.identityservice.repository.OutboxEventRepository;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class KeycloakAdminService {

    private static final String USER_CREATED_TOPIC = "user.created";
    private static final String USER_ROLE_UPDATED_TOPIC = "user.role.updated";
    private static final String USER_STATUS_UPDATED_TOPIC = "user.status.updated";

    private final Keycloak keycloak;
    private final KeycloakConfig keycloakConfig;
    private final UserMapper userMapper;
    private final UserServiceClient userServiceClient;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public CreateUserResponse createUser(CreateUserRequest request) {
        UserRepresentation user = userMapper.toKeycloakUser(request);
        RealmResource realmResource = keycloak.realm(keycloakConfig.getRealm());

        String userId;
        try (Response response = realmResource.users().create(user)) {
            if (response.getStatus() >= 400) {
                throw new ResponseStatusException(
                        HttpStatus.valueOf(response.getStatus()),
                        "Failed to create user in Keycloak: " + response.readEntity(String.class));
            }
            userId = CreatedResponseUtil.getCreatedId(response);
        }

        String roleName = request.role() != null ? request.role().name() : CreateUserRequest.Role.USER.name();
        try {
            RoleRepresentation role = realmResource.roles().get(roleName).toRepresentation();
            realmResource.users().get(userId).roles().realmLevel().add(List.of(role));

            String payload = objectMapper.writeValueAsString(new UserCreatedEvent(
                    userId,
                    request.username(),
                    request.email(),
                    request.firstName(),
                    request.lastName(),
                    roleName
            ));
            outboxEventRepository.save(OutboxEvent.builder()
                    .aggregateId(userId)
                    .topic(USER_CREATED_TOPIC)
                    .payload(payload)
                    .build());
        } catch (Exception ex) {
            log.error("Failed to sync user {} to user-service, rolling back Keycloak user", userId, ex);
            realmResource.users().delete(userId);
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to sync user profile to user-service: " + ex.getMessage(), ex);
        }

        return new CreateUserResponse(userId, request.username(), request.email(), roleName);
    }

    public void updateUserRole(String userId, CreateUserRequest.Role newRole) {
        RealmResource realmResource = keycloak.realm(keycloakConfig.getRealm());
        var userRoles = realmResource.users().get(userId).roles().realmLevel();

        List<RoleRepresentation> managedRoles = Arrays.stream(CreateUserRequest.Role.values())
                .map(role -> realmResource.roles().get(role.name()).toRepresentation())
                .toList();
        userRoles.remove(managedRoles);

        RoleRepresentation targetRole = realmResource.roles().get(newRole.name()).toRepresentation();
        userRoles.add(List.of(targetRole));

        saveOutboxEvent(userId, USER_ROLE_UPDATED_TOPIC, new UserRoleUpdatedEvent(userId, newRole.name()));
    }

    public void updateUserStatus(String userId, boolean enabled) {
        RealmResource realmResource = keycloak.realm(keycloakConfig.getRealm());
        var userResource = realmResource.users().get(userId);
        UserRepresentation user = userResource.toRepresentation();
        user.setEnabled(enabled);
        userResource.update(user);

        if (!enabled) {
            userResource.logout();
        }

        saveOutboxEvent(userId, USER_STATUS_UPDATED_TOPIC, new UserStatusUpdatedEvent(userId, enabled));
    }

    private void saveOutboxEvent(String aggregateId, String topic, Object event) {
        try {
            outboxEventRepository.save(OutboxEvent.builder()
                    .aggregateId(aggregateId)
                    .topic(topic)
                    .payload(objectMapper.writeValueAsString(event))
                    .build());
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to serialize outbox event", ex);
        }
    }
}
