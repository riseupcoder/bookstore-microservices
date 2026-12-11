package com.riseupcoder.catalogservice.selleroffer.dto.request;

import java.math.BigDecimal;

public record UpdateSellerOfferRequest(

        BigDecimal price,

        boolean available
) {
}
