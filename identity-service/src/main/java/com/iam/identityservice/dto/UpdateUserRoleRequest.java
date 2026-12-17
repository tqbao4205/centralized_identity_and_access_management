package com.iam.identityservice.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateUserRoleRequest(
        @NotNull(message = "Role is required")
        CreateUserRequest.Role role
) {
}
