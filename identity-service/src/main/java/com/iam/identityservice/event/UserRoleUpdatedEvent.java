package com.iam.identityservice.event;

public record UserRoleUpdatedEvent(
        String id,
        String role
) {
}
