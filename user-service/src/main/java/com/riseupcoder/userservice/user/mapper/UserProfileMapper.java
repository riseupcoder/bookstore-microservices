package com.riseupcoder.userservice.user.mapper;

import com.riseupcoder.userservice.user.UserProfile;
import com.riseupcoder.userservice.user.dto.response.UserProfileResponse;
import org.springframework.stereotype.Component;

@Component
public class UserProfileMapper {

    public UserProfileResponse toUserProfileResponse(UserProfile userProfile) {

        return UserProfileResponse.builder()
                .id(userProfile.getId())
                .displayName(userProfile.getDisplayName())
                .createdAt(userProfile.getCreatedAt())
                .updatedAt(userProfile.getUpdatedAt())
                .build();
    }


}
