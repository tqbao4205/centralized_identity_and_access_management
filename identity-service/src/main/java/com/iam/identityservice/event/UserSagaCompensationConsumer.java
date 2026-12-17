package com.iam.identityservice.event;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iam.identityservice.config.KeycloakConfig;
import jakarta.ws.rs.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserSagaCompensationConsumer {

    private final Keycloak keycloak;
    private final KeycloakConfig keycloakConfig;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "user.creation.failed", groupId = "identity-service-group")
    public void handleUserCreationFailed(String payload) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            String userId = node.path("userId").asText(null);
            String reason = node.path("reason").asText("unknown");

            if (userId == null || userId.isBlank()) {
                log.warn("Received user.creation.failed without userId: {}", payload);
                return;
            }

            keycloak.realm(keycloakConfig.getRealm()).users().delete(userId);
            log.info("Saga compensation: deleted Keycloak userId={} due to reason={}", userId, reason);
        } catch (NotFoundException ex) {
            log.info("Saga compensation: Keycloak user already deleted, skipping");
        } catch (Exception ex) {
            log.error("Saga compensation failed for payload={}", payload, ex);
        }
    }
}
