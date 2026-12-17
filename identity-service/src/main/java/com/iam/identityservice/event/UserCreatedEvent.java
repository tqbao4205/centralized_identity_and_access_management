package com.iam.identityservice.event;

public record UserCreatedEvent(
        String id,
        String username,
        String email,
        String firstName,
        String lastName,
        String role
) {
}
