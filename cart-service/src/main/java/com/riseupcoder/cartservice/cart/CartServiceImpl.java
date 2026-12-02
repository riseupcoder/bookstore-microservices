package com.riseupcoder.cartservice.cart;

import com.riseupcoder.cartservice.cart.dto.request.AddCartItemRequest;
import com.riseupcoder.cartservice.cart.dto.request.UpdateCartItemRequest;
import com.riseupcoder.cartservice.cart.dto.response.CartItemDetailResponse;
import com.riseupcoder.cartservice.cart.dto.response.CartItemResponse;
import com.riseupcoder.cartservice.cart.dto.response.CartResponse;
import com.riseupcoder.cartservice.cart.mapper.CartMapper;
import com.riseupcoder.cartservice.grpc.CatalogGrpcClient;
import com.riseupcoder.catalogservice.grpc.BookInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CartServiceImpl implements CartService {

    private final CartItemRepository cartItemRepository;
    private final CartRepository cartRepository;
    private final CartMapper cartMapper;
    private final CatalogGrpcClient catalogGrpcClient;

    public CartServiceImpl(CartItemRepository cartItemRepository, CartRepository cartRepository, CartMapper cartMapper, CatalogGrpcClient catalogGrpcClient) {
        this.cartItemRepository = cartItemRepository;
        this.cartRepository = cartRepository;
        this.cartMapper = cartMapper;
        this.catalogGrpcClient = catalogGrpcClient;
    }

    @Override
    public CartResponse getCart(String customerId) {

        List<CartItem> cartItems = cartItemRepository.findAllByCustomerId(customerId);

        // return immediately if there are no items in the cart
        if (cartItems.isEmpty()) {
            return cartMapper.toCartResponse(List.of());
        }

        // Extract books id
        List<Long> bookIds = new ArrayList<>();

        cartItems.forEach(cartItem -> {
            bookIds.add(cartItem.getBookId());
        });

        // fetch essential book info from catalog-service
        List<BookInfo> bookInfos = catalogGrpcClient.getBooksById(bookIds);

        Map<Long, BookInfo> bookInfoMap = new HashMap<>();

        bookInfos.forEach(bookInfo -> {
            bookInfoMap.put(bookInfo.getId(), bookInfo);
        });

        List<CartItemDetailResponse> cartItemDetailResponses =
                cartItems.stream()
                        .map(cartItem ->
                                cartMapper.toCartItemDetailResponse(
                                        cartItem, bookInfoMap.get(cartItem.getBookId())
                                ))
                        .toList();

        return cartMapper.toCartResponse(cartItemDetailResponses);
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

        boolean bookExists = catalogGrpcClient.bookExists(addCartItemRequest.bookId());

        if (!bookExists) {
            throw new RuntimeException("Book with bookId: "
                    + addCartItemRequest.bookId() + " doesn't exists.");
        }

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
