package com.riseupcoder.userservice.user.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateProfileRequest(
        @NotBlank(message = "Display Name is required")
        String displayName
) {
}
