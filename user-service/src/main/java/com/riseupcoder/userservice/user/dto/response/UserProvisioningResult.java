package com.riseupcoder.userservice.user.dto.response;

public record UserProvisioningResult(
        UserProfileResponse userProfileResponse,
        boolean created
) {
}
