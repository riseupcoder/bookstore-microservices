package com.riseupcoder.cartservice.cart.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;

@Builder
public record CartItemDetailResponse(
        Long id,
        Long bookId,
        String title,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal subtotal,
        boolean available,
        Instant createdAt,
        Instant updatedAt
) {
}
