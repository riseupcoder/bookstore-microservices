package com.riseupcoder.userservice.seller.dto.request;

import jakarta.validation.constraints.NotBlank;

public record SellerOnboardingRequest(

        @NotBlank(message = "Store name is required")
        String storeName,

        String description

) {
}
