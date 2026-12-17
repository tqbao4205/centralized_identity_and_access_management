package com.iam.userservice.dto;

import java.time.Instant;

public record UserProfileResponse(
        String id,
        String username,
        String email,
        String firstName,
        String lastName,
        String role,
        boolean enabled,
        Instant createdAt
) {
}
