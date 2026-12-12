package com.riseupcoder.cartservice.cart.dto.response;

import lombok.Builder;

import java.time.Instant;

@Builder
public record CartItemResponse(
        Long id,
        Long offerId,
        Integer quantity,
        Instant createdAt,
        Instant updatedAt
) {
}
