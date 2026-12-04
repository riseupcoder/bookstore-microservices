package com.riseupcoder.userservice.user;

import com.riseupcoder.userservice.common.exception.APIException;
import com.riseupcoder.userservice.user.dto.request.UpdateProfileRequest;
import com.riseupcoder.userservice.user.dto.response.UserProfileResponse;
import com.riseupcoder.userservice.user.dto.response.UserProvisioningResult;
import com.riseupcoder.userservice.user.mapper.UserProfileMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserProfileMapper userProfileMapper;

    public UserServiceImpl(UserRepository userRepository, UserProfileMapper userProfileMapper) {
        this.userRepository = userRepository;
        this.userProfileMapper = userProfileMapper;
    }

    @Override
    public UserProfileResponse getUser(String userId) {
        UserProfile userProfile = userRepository.findById(userId)
                .orElseThrow(() -> new APIException(
                        "User Profile Not Found",
                        "The authenticated user's profile has not been provisioned.",
                        HttpStatus.NOT_FOUND
                ));

        return userProfileMapper.toUserProfileResponse(userProfile);
    }

    @Transactional
    @Override
    public UserProvisioningResult createUser(String userId, String displayName) {

        Optional<UserProfile> existingProfile = userRepository.findById(userId);

        boolean isProfileExists = existingProfile.isEmpty();

        UserProfile userProfile = existingProfile
                .orElseGet(() -> {
                    UserProfile newProfile = new UserProfile();
                    newProfile.setId(userId);
                    newProfile.setDisplayName(displayName);
                    return newProfile;
                });

        UserProfile savedProfile = userRepository.save(userProfile);

        return new UserProvisioningResult(
                userProfileMapper.toUserProfileResponse(savedProfile),
                isProfileExists
        );
    }

    @Transactional
    @Override
    public UserProfileResponse updateUser(String userId, UpdateProfileRequest request) {

        UserProfile userProfile = userRepository.findById(userId)
                .orElseThrow(() -> new APIException(
                        "User Profile Not Found",
                        "The authenticated user's profile has not been provisioned.",
                        HttpStatus.NOT_FOUND
                ));

        userProfile.setDisplayName(request.displayName());

        return userProfileMapper.toUserProfileResponse(userProfile);
    }
}
