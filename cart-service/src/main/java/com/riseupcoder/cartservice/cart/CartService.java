package com.riseupcoder.cartservice.cart;

import com.riseupcoder.cartservice.cart.dto.request.AddCartItemRequest;
import com.riseupcoder.cartservice.cart.dto.request.UpdateCartItemRequest;
import com.riseupcoder.cartservice.cart.dto.response.CartItemResponse;
import com.riseupcoder.cartservice.cart.dto.response.CartResponse;

public interface CartService {

    CartResponse getCart(String customerId);

    CartItemResponse addItem(String customerId, AddCartItemRequest addCartItemRequest);

    CartItemResponse updateItem(String customerId, Long cartItemId, UpdateCartItemRequest updateCartItemRequest);

    void removeItem(String customerId, Long cartItemId);

    void clearCart(String customerId);

}
