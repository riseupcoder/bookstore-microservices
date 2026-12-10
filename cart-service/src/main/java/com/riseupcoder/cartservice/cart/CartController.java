package com.riseupcoder.cartservice.cart;

import com.riseupcoder.cartservice.cart.dto.request.AddCartItemRequest;
import com.riseupcoder.cartservice.cart.dto.request.UpdateCartItemRequest;
import com.riseupcoder.cartservice.cart.dto.response.CartItemResponse;
import com.riseupcoder.cartservice.cart.dto.response.CartResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/cart")
    public ResponseEntity<CartResponse> getCart(
            @AuthenticationPrincipal Jwt jwt
    ) {
        CartResponse cartResponse = cartService.getCart(jwt.getSubject());
        return ResponseEntity.ok(cartResponse);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/cart")
    public ResponseEntity<CartItemResponse> addItem(
            @Valid @RequestBody AddCartItemRequest addCartItemRequest,
            @AuthenticationPrincipal Jwt jwt
    ) {
        CartItemResponse savedCartItem = cartService.addItem(jwt.getSubject(), addCartItemRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCartItem);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PutMapping("/cart/items/{id}")
    public ResponseEntity<CartItemResponse> updateItem(
            @PathVariable("id") Long cartItemId,
            @Valid @RequestBody UpdateCartItemRequest updateCartItemRequest,
            @AuthenticationPrincipal Jwt jwt
    ) {

        CartItemResponse updatedCartItem = cartService.updateItem(jwt.getSubject(), cartItemId,
                updateCartItemRequest
        );

        return ResponseEntity.ok(updatedCartItem);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @DeleteMapping("/cart/items/{id}")
    public ResponseEntity<Void> removeItem(
            @PathVariable("id") Long cartItemId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        cartService.removeItem(jwt.getSubject(), cartItemId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @DeleteMapping("/cart")
    public ResponseEntity<Void> clearCart(
            @AuthenticationPrincipal Jwt jwt
    ) {
        cartService.clearCart(jwt.getSubject());
        return ResponseEntity.noContent().build();
    }
}
