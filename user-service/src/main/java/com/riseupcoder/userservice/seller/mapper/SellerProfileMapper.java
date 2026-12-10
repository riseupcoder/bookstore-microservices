package com.riseupcoder.userservice.seller.mapper;

import com.riseupcoder.userservice.seller.SellerProfile;
import com.riseupcoder.userservice.seller.dto.request.UpdateSellerProfileRequest;
import com.riseupcoder.userservice.seller.dto.response.SellerProfileResponse;
import org.springframework.stereotype.Component;

@Component
public class SellerProfileMapper {

    public SellerProfileResponse toSellerProfileResponse(SellerProfile sellerProfile) {

        return SellerProfileResponse.builder()
                .id(sellerProfile.getId())
                .storeName(sellerProfile.getStoreName())
                .description(sellerProfile.getDescription())
                .status(sellerProfile.getStatus())
                .createdAt(sellerProfile.getCreatedAt())
                .updatedAt(sellerProfile.getUpdatedAt())
                .build();
    }

    public void updateSellerProfile(UpdateSellerProfileRequest updateRequest,
            SellerProfile sellerProfile) {

        sellerProfile.setStoreName(updateRequest.storeName());
        sellerProfile.setDescription(updateRequest.description());
    }

}
