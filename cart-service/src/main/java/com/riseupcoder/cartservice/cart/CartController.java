package com.riseupcoder.cartservice.cart;

import com.riseupcoder.cartservice.cart.dto.request.AddCartItemRequest;
import com.riseupcoder.cartservice.cart.dto.request.UpdateCartItemRequest;
import com.riseupcoder.cartservice.cart.dto.response.CartItemResponse;
import com.riseupcoder.cartservice.cart.dto.response.CartResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class CartController {

    private final CartService cartService;

    private static final String CUSTOMER_ID = "customer-1";

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/cart")
    public ResponseEntity<CartResponse> getCart() {
        CartResponse cartResponse = cartService.getCart(CUSTOMER_ID);
        return ResponseEntity.ok(cartResponse);
    }

    @PostMapping("/cart")
    public ResponseEntity<CartItemResponse> addItem(
            @Valid @RequestBody AddCartItemRequest addCartItemRequest
    ) {
        CartItemResponse savedCartItem = cartService.addItem(CUSTOMER_ID, addCartItemRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCartItem);
    }

    @PutMapping("/cart/items/{id}")
    public ResponseEntity<CartItemResponse> updateItem(@PathVariable("id") Long cartItemId,
            @Valid @RequestBody UpdateCartItemRequest updateCartItemRequest
    ) {

        CartItemResponse updatedCartItem = cartService.updateItem(CUSTOMER_ID, cartItemId,
                updateCartItemRequest
        );

        return ResponseEntity.ok(updatedCartItem);
    }

    @DeleteMapping("/cart/items/{id}")
    public ResponseEntity<Void> removeItem(@PathVariable("id") Long cartItemId) {
        cartService.removeItem(CUSTOMER_ID, cartItemId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/cart")
    public ResponseEntity<Void> clearCart() {
        cartService.clearCart(CUSTOMER_ID);
        return ResponseEntity.noContent().build();
    }
}
