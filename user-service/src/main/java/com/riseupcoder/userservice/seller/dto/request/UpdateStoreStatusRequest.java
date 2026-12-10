package com.riseupcoder.userservice.seller.dto.request;

import com.riseupcoder.userservice.seller.StoreStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStoreStatusRequest(
        @NotNull(message = "Status must be provided")
        StoreStatus status
) {
}
