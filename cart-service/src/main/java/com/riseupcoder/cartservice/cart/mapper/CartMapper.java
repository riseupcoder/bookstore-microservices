package com.riseupcoder.cartservice.cart.mapper;

import com.riseupcoder.cartservice.cart.CartItem;
import com.riseupcoder.cartservice.cart.dto.request.AddCartItemRequest;
import com.riseupcoder.cartservice.cart.dto.request.UpdateCartItemRequest;
import com.riseupcoder.cartservice.cart.dto.response.CartItemDetailResponse;
import com.riseupcoder.cartservice.cart.dto.response.CartItemResponse;
import com.riseupcoder.cartservice.cart.dto.response.CartResponse;
import com.riseupcoder.catalogservice.grpc.BookInfo;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class CartMapper {

    public CartItemResponse toCartItemResponse(CartItem item) {

        return CartItemResponse.builder()
                .id(item.getId())
                .bookId(item.getBookId())
                .quantity(item.getQuantity())
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                .build();
    }

    public CartItemDetailResponse toCartItemDetailResponse(CartItem item, BookInfo bookInfo) {

        if (bookInfo == null) {
            return CartItemDetailResponse.builder()
                    .id(item.getId())
                    .bookId(item.getBookId())
                    .quantity(item.getQuantity())
                    .createdAt(item.getCreatedAt())
                    .updatedAt(item.getUpdatedAt())
                    .available(false)
                    .build();
        }

        BigDecimal unitPrice = new BigDecimal(bookInfo.getPrice());

        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));

        return CartItemDetailResponse.builder()
                .id(item.getId())
                .bookId(item.getBookId())
                .quantity(item.getQuantity())
                .title(bookInfo.getTitle())
                .unitPrice(unitPrice)
                .subtotal(subtotal)
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                .available(true)
                .build();
    }

    public CartItem toEntity(AddCartItemRequest itemRequest) {

        CartItem cartItem = new CartItem();

        cartItem.setBookId(itemRequest.bookId());
        cartItem.setQuantity(itemRequest.quantity());

        return cartItem;
    }

    public void updateEntity(CartItem cartItem, UpdateCartItemRequest request) {
        cartItem.setQuantity(request.quantity());
    }

    public CartResponse toCartResponse(List<CartItemDetailResponse> cartItems) {

        BigDecimal totalPrice = BigDecimal.ZERO;

        for (CartItemDetailResponse cartItem : cartItems) {

            if (cartItem.available()) {
                totalPrice = totalPrice.add(cartItem.subtotal());
            }
        }

        return new CartResponse(cartItems, totalPrice);
    }
}
