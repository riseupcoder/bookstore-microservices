package com.riseupcoder.userservice.seller;

import com.riseupcoder.userservice.seller.dto.request.SellerOnboardingRequest;
import com.riseupcoder.userservice.seller.dto.request.UpdateSellerProfileRequest;
import com.riseupcoder.userservice.seller.dto.request.UpdateStoreStatusRequest;
import com.riseupcoder.userservice.seller.dto.response.SellerProfileResponse;

public interface SellerService {

    SellerProfileResponse onboardSeller(String userId, SellerOnboardingRequest request);

    SellerProfileResponse getSellerProfile(String userId);

    SellerProfileResponse updateSellerProfile(String userId, UpdateSellerProfileRequest request);

    SellerProfileResponse updateStoreStatus(String userId, UpdateStoreStatusRequest request);
}
