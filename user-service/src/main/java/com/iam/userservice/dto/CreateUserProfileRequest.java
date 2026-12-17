package com.iam.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateUserProfileRequest(
        @NotBlank(message = "User ID is required")
        String id,

        @NotBlank(message = "Username is required")
        String username,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        String email,

        String firstName,
        String lastName,

        @NotBlank(message = "Role is required")
        String role
) {
}
