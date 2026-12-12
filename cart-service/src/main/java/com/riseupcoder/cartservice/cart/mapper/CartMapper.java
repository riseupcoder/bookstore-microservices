package com.riseupcoder.cartservice.cart.mapper;

import com.riseupcoder.cartservice.cart.CartItem;
import com.riseupcoder.cartservice.cart.dto.request.AddCartItemRequest;
import com.riseupcoder.cartservice.cart.dto.request.UpdateCartItemRequest;
import com.riseupcoder.cartservice.cart.dto.response.CartItemDetailResponse;
import com.riseupcoder.cartservice.cart.dto.response.CartItemResponse;
import com.riseupcoder.cartservice.cart.dto.response.CartResponse;
import com.riseupcoder.catalogservice.grpc.BookInfo;
import com.riseupcoder.catalogservice.grpc.SellerOfferInfo;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class CartMapper {

    public CartItemResponse toCartItemResponse(CartItem item) {

        return CartItemResponse.builder()
                .id(item.getId())
                .offerId(item.getOfferId())
                .quantity(item.getQuantity())
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                .build();
    }

    public CartItemDetailResponse toCartItemDetailResponse(CartItem item, SellerOfferInfo sellerOfferInfo) {

        if (sellerOfferInfo == null) {
            return CartItemDetailResponse.builder()
                    .id(item.getId())
                    .offerId(item.getOfferId())
                    .quantity(item.getQuantity())
                    .offerAvailable(false)
                    .createdAt(item.getCreatedAt())
                    .updatedAt(item.getUpdatedAt())
                    .build();
        }

        BigDecimal unitPrice = new BigDecimal(sellerOfferInfo.getPrice());

        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));

        BookInfo book = sellerOfferInfo.getBook();

        CartItemDetailResponse.BookSummary bookSummary = new CartItemDetailResponse.BookSummary(
                book.getBookId(),
                book.getTitle(),
                book.getImageUrl()
        );

        return CartItemDetailResponse.builder()
                .id(item.getId())
                .offerId(sellerOfferInfo.getOfferId())
                .quantity(item.getQuantity())
                .unitPrice(unitPrice)
                .subtotal(subtotal)
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                .offerAvailable(sellerOfferInfo.getAvailable())
                .book(bookSummary)
                .build();
    }

    public CartItem toEntity(AddCartItemRequest itemRequest) {

        CartItem cartItem = new CartItem();

        cartItem.setOfferId(itemRequest.offerId());
        cartItem.setQuantity(itemRequest.quantity());

        return cartItem;
    }

    public void updateEntity(CartItem cartItem, UpdateCartItemRequest request) {
        cartItem.setQuantity(request.quantity());
    }

    public CartResponse toCartResponse(List<CartItemDetailResponse> cartItems) {

        BigDecimal totalPrice = BigDecimal.ZERO;

        for (CartItemDetailResponse cartItem : cartItems) {

            if (cartItem.offerAvailable()) {
                totalPrice = totalPrice.add(cartItem.subtotal());
            }
        }

        return new CartResponse(cartItems, totalPrice);
    }
}
