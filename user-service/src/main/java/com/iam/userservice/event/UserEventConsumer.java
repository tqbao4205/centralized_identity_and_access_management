package com.iam.userservice.event;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iam.userservice.entity.User;
import com.iam.userservice.repository.UserRepository;
import com.iam.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserEventConsumer {

    public static final String USER_CREATION_FAILED_TOPIC = "user.creation.failed";

    private final UserRepository userRepository;
    private final UserService userService;
    private final KafkaTemplate<String, UserCreationFailedEvent> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Transactional
    @RetryableTopic(attempts = "3", backoff = @Backoff(delay = 2000))
    @KafkaListener(topics = "user.created", groupId = "user-service-group")
    public void handleUserCreated(String payload) throws Exception {
        UserCreatedEvent event = objectMapper.readValue(payload, UserCreatedEvent.class);
        if (userRepository.existsById(event.id())) {
            log.info("User {} already exists in PostgreSQL, skipping duplicate event", event.id());
            return;
        }

        User user = User.builder()
                .id(event.id())
                .username(event.username())
                .email(event.email())
                .firstName(event.firstName())
                .lastName(event.lastName())
                .role(event.role())
                .enabled(true)
                .build();
        userRepository.save(user);
        log.info("Saved user {} from Kafka topic user.created", event.id());
    }

    @KafkaListener(topics = "user.role.updated", groupId = "user-service-group")
    public void handleUserRoleUpdated(String payload) throws Exception {
        JsonNode node = objectMapper.readTree(payload);
        String userId = node.get("id").asText();
        String role = node.get("role").asText();
        userService.updateUserRole(userId, role);
        log.info("Updated role={} for userId={} from Kafka", role, userId);
    }

    @KafkaListener(topics = "user.status.updated", groupId = "user-service-group")
    public void handleUserStatusUpdated(String payload) throws Exception {
        JsonNode node = objectMapper.readTree(payload);
        String userId = node.get("id").asText();
        boolean enabled = node.get("enabled").asBoolean();
        userService.updateUserStatus(userId, enabled);
        log.info("Updated enabled={} for userId={} from Kafka", enabled, userId);
    }

    @DltHandler
    public void handleDlt(String payload) {
        try {
            UserCreatedEvent event = objectMapper.readValue(payload, UserCreatedEvent.class);
            log.error("Failed to process UserCreatedEvent for userId={} after retries, publishing Saga compensation event", event.id());
            kafkaTemplate.send(USER_CREATION_FAILED_TOPIC, event.id(),
                    new UserCreationFailedEvent(event.id(), "Failed to persist user profile after retries"));
        } catch (Exception ex) {
            log.error("Failed to parse DLT payload={}", payload, ex);
        }
    }
}
