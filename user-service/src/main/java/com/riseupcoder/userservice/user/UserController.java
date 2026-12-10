package com.riseupcoder.userservice.user;

import com.riseupcoder.userservice.user.dto.request.UpdateProfileRequest;
import com.riseupcoder.userservice.user.dto.response.UserProfileResponse;
import com.riseupcoder.userservice.user.dto.response.UserProvisioningResult;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PreAuthorize("hasAnyRole('CUSTOMER', 'SELLER')")
    @GetMapping("/users/me")
    public ResponseEntity<UserProfileResponse> getUser(
            @AuthenticationPrincipal Jwt jwt
    ) {

        UserProfileResponse user = userService.getUser(jwt.getSubject());
        return ResponseEntity.ok(user);
    }

    @PreAuthorize("hasAnyRole('CUSTOMER', 'SELLER')")
    @PostMapping("/users/me")
    public ResponseEntity<UserProfileResponse> createUser(
            @AuthenticationPrincipal Jwt jwt
    ) {
        String userId = jwt.getSubject();
        String displayName = jwt.getClaimAsString("name");

        UserProvisioningResult result = userService.createUser(userId, displayName);
        if (result.created()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(result.userProfileResponse());
        }

        return ResponseEntity.ok(result.userProfileResponse());
    }

    @PreAuthorize("hasAnyRole('CUSTOMER', 'SELLER')")
    @PutMapping("/users/me")
    public ResponseEntity<UserProfileResponse> updateUser(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UpdateProfileRequest request
    ) {

        UserProfileResponse updatedUserProfile = userService.updateUser(jwt.getSubject(), request);

        return ResponseEntity.ok(updatedUserProfile);
    }
}
