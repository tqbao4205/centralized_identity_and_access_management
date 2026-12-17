package com.iam.identityservice.dto;

public record CreateUserResponse(
        String userId,
        String username,
        String email,
        String role
) {
}
