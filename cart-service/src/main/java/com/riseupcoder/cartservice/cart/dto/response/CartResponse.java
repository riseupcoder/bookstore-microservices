package com.riseupcoder.cartservice.cart.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(List<CartItemDetailResponse> items, BigDecimal totalPrice) {
}
