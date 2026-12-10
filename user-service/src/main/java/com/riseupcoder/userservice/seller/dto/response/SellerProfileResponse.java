package com.riseupcoder.userservice.seller.dto.response;

import com.riseupcoder.userservice.seller.StoreStatus;
import lombok.Builder;

import java.time.Instant;

@Builder
public record SellerProfileResponse(
        Long id,
        String storeName,
        String description,
        StoreStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
