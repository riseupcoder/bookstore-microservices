package com.riseupcoder.catalogservice.selleroffer.dto.response;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record SellerOfferResponse(
        Long id,
        String sellerUserId,
        BigDecimal price,
        boolean available,
        BookSummary book
) {

    public record BookSummary(
            Long bookId,
            String title,
            String imageUrl
    ) {
    }
}
