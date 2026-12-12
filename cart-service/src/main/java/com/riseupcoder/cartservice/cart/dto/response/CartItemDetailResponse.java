package com.riseupcoder.cartservice.cart.dto.response;

import com.riseupcoder.catalogservice.grpc.BookInfo;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;

@Builder
public record CartItemDetailResponse(
        Long id,
        Long offerId,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal subtotal,
        boolean offerAvailable,
        Instant createdAt,
        Instant updatedAt,
        BookSummary book
) {

    public record BookSummary(
            Long bookId,
            String title,
            String imageUrl
    ) {

    }
}
