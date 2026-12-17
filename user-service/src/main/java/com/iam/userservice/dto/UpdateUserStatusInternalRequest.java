package com.iam.userservice.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusInternalRequest(
        @NotNull(message = "Enabled status is required")
        Boolean enabled
) {
}
