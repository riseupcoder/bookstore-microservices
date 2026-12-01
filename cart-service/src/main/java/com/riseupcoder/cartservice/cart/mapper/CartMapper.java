package com.riseupcoder.cartservice.cart.mapper;

import com.riseupcoder.cartservice.cart.CartItem;
import com.riseupcoder.cartservice.cart.dto.request.AddCartItemRequest;
import com.riseupcoder.cartservice.cart.dto.request.UpdateCartItemRequest;
import com.riseupcoder.cartservice.cart.dto.response.CartItemResponse;
import com.riseupcoder.cartservice.cart.dto.response.CartResponse;
import org.springframework.stereotype.Component;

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

    public CartItem toEntity(AddCartItemRequest itemRequest) {

        CartItem cartItem = new CartItem();

        cartItem.setBookId(itemRequest.bookId());
        cartItem.setQuantity(itemRequest.quantity());

        return cartItem;
    }

    public void updateEntity(CartItem cartItem, UpdateCartItemRequest request) {
        cartItem.setQuantity(request.quantity());
    }

    public CartResponse toCartResponse(List<CartItemResponse> cartItems) {
        return new CartResponse(cartItems);
    }
}
