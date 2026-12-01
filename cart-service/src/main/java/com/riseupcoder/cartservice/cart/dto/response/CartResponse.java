package com.riseupcoder.cartservice.cart.dto.response;

import java.util.List;

public record CartResponse(
        List<CartItemResponse> items
) {
}
