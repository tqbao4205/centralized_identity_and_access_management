package com.iam.userservice.event;

public record UserCreationFailedEvent(
        String userId,
        String reason
) {
}
