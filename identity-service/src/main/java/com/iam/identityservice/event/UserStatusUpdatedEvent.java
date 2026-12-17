package com.iam.identityservice.event;

public record UserStatusUpdatedEvent(
        String id,
        boolean enabled
) {
}
