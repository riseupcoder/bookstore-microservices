package com.riseupcoder.userservice.seller;

import com.riseupcoder.userservice.seller.dto.request.SellerOnboardingRequest;
import com.riseupcoder.userservice.seller.dto.request.UpdateSellerProfileRequest;
import com.riseupcoder.userservice.seller.dto.request.UpdateStoreStatusRequest;
import com.riseupcoder.userservice.seller.dto.response.SellerProfileResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/sellers")
public class SellerController {

    private final SellerService sellerService;

    public SellerController(SellerService sellerService) {
        this.sellerService = sellerService;
    }

    @PreAuthorize("hasRole('SELLER')")
    @GetMapping("/me")
    public ResponseEntity<SellerProfileResponse> getSellerProfile(
            @AuthenticationPrincipal Jwt jwt
    ) {
        SellerProfileResponse sellerProfile = sellerService.getSellerProfile(jwt.getSubject());

        return ResponseEntity.ok(sellerProfile);
    }

    @PostMapping("/onboard")
    public ResponseEntity<SellerProfileResponse> createSellerProfile(
            @Valid @RequestBody SellerOnboardingRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        SellerProfileResponse savedProfile = sellerService.onboardSeller(jwt.getSubject(), request);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedProfile);
    }

    @PreAuthorize("hasRole('SELLER')")
    @PutMapping("/me")
    public ResponseEntity<SellerProfileResponse> updateSellerProfile(
            @Valid @RequestBody UpdateSellerProfileRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        SellerProfileResponse updatedProfile = sellerService.updateSellerProfile(jwt.getSubject(), request);

        return ResponseEntity.ok(updatedProfile);
    }

    @PreAuthorize("hasRole('SELLER')")
    @PatchMapping("/me/status")
    public ResponseEntity<SellerProfileResponse> updateStoreStatus(
            @Valid @RequestBody UpdateStoreStatusRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        SellerProfileResponse updatedProfile = sellerService.updateStoreStatus(jwt.getSubject(), request);

        return ResponseEntity.ok(updatedProfile);
    }
}
