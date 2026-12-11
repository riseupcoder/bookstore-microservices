package com.riseupcoder.catalogservice.selleroffer.dto.request;

import java.math.BigDecimal;

public record CreateSellerOfferRequest(

        BigDecimal price,

        boolean available
) {
}
