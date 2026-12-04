package com.riseupcoder.userservice.user;

import com.riseupcoder.userservice.user.dto.request.UpdateProfileRequest;
import com.riseupcoder.userservice.user.dto.response.UserProfileResponse;
import com.riseupcoder.userservice.user.dto.response.UserProvisioningResult;

public interface UserService {

    UserProfileResponse getUser(String userId);

    UserProvisioningResult createUser(String userId, String displayName);

    UserProfileResponse updateUser(String userId, UpdateProfileRequest request);
}
