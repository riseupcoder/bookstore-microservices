package com.riseupcoder.catalogservice.selleroffer.dto.response;

import lombok.Builder;

import java.util.List;

@Builder
public record SellerOfferPageResponse(List<SellerOfferResponse> sellerOffers, int page, int pageSize,
                                      long totalElements, int totalPages, boolean isLastPage) {
}
