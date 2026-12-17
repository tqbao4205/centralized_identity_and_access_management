package com.iam.userservice.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateUserRoleInternalRequest(
        @NotBlank(message = "Role is required")
        String role
) {
}
