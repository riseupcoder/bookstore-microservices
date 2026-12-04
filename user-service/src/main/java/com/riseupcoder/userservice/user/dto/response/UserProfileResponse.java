package com.riseupcoder.userservice.user.dto.response;

import lombok.Builder;

import java.time.Instant;

@Builder
public record UserProfileResponse(String id, String displayName, Instant createdAt,
                                  Instant updatedAt) {
}
