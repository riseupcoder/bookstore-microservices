package com.riseupcoder.cartservice.cart;

import com.riseupcoder.cartservice.cart.dto.request.AddCartItemRequest;
import com.riseupcoder.cartservice.cart.dto.request.UpdateCartItemRequest;
import com.riseupcoder.cartservice.cart.dto.response.CartItemResponse;
import com.riseupcoder.cartservice.cart.dto.response.CartResponse;
import com.riseupcoder.cartservice.cart.mapper.CartMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CartServiceImpl implements CartService {

    private final CartItemRepository cartItemRepository;
    private final CartRepository cartRepository;
    private final CartMapper cartMapper;

    public CartServiceImpl(CartItemRepository cartItemRepository, CartRepository cartRepository, CartMapper cartMapper) {
        this.cartItemRepository = cartItemRepository;
        this.cartRepository = cartRepository;
        this.cartMapper = cartMapper;
    }

    @Override
    public CartResponse getCart(String customerId) {

        List<CartItem> cartItems = cartItemRepository.findAllByCustomerId(customerId);

        List<CartItemResponse> cartItemResponses = cartItems.stream()
                .map(cartMapper::toCartItemResponse)
                .toList();

        return cartMapper.toCartResponse(cartItemResponses);
    }

    @Transactional
    @Override
    public CartItemResponse addItem(String customerId, AddCartItemRequest addCartItemRequest) {

        // cart
        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setCustomerId(customerId);
                    return cartRepository.save(newCart);
                });

        // TODO: check whether the requested book exists or not using gRPC communication with catalog-service

        Optional<CartItem> existingCartItem = cartItemRepository
                .findByCartIdAndBookId(cart.getId(), addCartItemRequest.bookId());

        CartItem cartItem;

        if (existingCartItem.isPresent()) {

            cartItem = existingCartItem.get();
            cartItem.setQuantity(cartItem.getQuantity() + addCartItemRequest.quantity());
        } else {
            cartItem = cartMapper.toEntity(addCartItemRequest);
            cartItem.setCart(cart);
            cartItemRepository.save(cartItem);
        }

        return cartMapper.toCartItemResponse(cartItem);
    }

    @Transactional
    @Override
    public CartItemResponse updateItem(String customerId, Long cartItemId, UpdateCartItemRequest updateCartItemRequest) {

        // cart
        Cart cart = cartRepository.findByCustomerId(customerId).orElseThrow(
                () -> new RuntimeException("Cart doesn't exists. Add items to the cart first"));

        // cart item
        CartItem existingCartItem = cartItemRepository.findByCartIdAndCartItemId(cart.getId(), cartItemId).orElseThrow(
                () -> new RuntimeException("Cart Item doesn't exists."));

        cartMapper.updateEntity(existingCartItem, updateCartItemRequest);

        return cartMapper.toCartItemResponse(existingCartItem);
    }

    @Transactional
    @Override
    public void removeItem(String customerId, Long cartItemId) {

        // cart
        Long cartId = cartRepository.findCartIdByCustomerId(customerId).orElseThrow(
                () -> new RuntimeException("Cart doesn't exists."));

        // cart item
        int deletedRowsCount = cartItemRepository.deleteByCartIdAndId(cartId, cartItemId);

        if (deletedRowsCount == 0) {
            throw new RuntimeException("Cart with Cart Item Id: " +
                    cartItemId + " doesn't exists");
        }
    }

    @Transactional
    @Override
    public void clearCart(String customerId) {

        // cart
        Long cartId = cartRepository.findCartIdByCustomerId(customerId).orElseThrow(
                () -> new RuntimeException("Cart doesn't exists"));

        cartItemRepository.deleteAllItemsByCartId(cartId);
    }
}
