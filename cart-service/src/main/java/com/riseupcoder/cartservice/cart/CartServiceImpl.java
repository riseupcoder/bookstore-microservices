package com.riseupcoder.cartservice.cart;

import com.riseupcoder.cartservice.cart.dto.request.AddCartItemRequest;
import com.riseupcoder.cartservice.cart.dto.request.UpdateCartItemRequest;
import com.riseupcoder.cartservice.cart.dto.response.CartItemDetailResponse;
import com.riseupcoder.cartservice.cart.dto.response.CartItemResponse;
import com.riseupcoder.cartservice.cart.dto.response.CartResponse;
import com.riseupcoder.cartservice.cart.mapper.CartMapper;
import com.riseupcoder.cartservice.exception.APIException;
import com.riseupcoder.cartservice.grpc.CatalogGrpcClient;
import com.riseupcoder.catalogservice.grpc.SellerOfferInfo;
import org.springframework.http.HttpStatus;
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

    @Transactional(readOnly = true)
    @Override
    public CartResponse getCart(String customerId) {

        List<CartItem> cartItems = cartItemRepository.findAllByCustomerId(customerId);

        // return immediately if there are no items in the cart
        if (cartItems.isEmpty()) {
            return cartMapper.toCartResponse(List.of());
        }

        // Extract offer ids
        List<Long> offerIds = new ArrayList<>();

        cartItems.forEach(cartItem -> offerIds.add(cartItem.getOfferId()));

        // fetch seller offers from catalog-service using gRPC
        List<SellerOfferInfo> sellerOfferInfos = catalogGrpcClient.getOffersByIds(offerIds);

        Map<Long, SellerOfferInfo> sellerOfferInfoMap = new HashMap<>();

        sellerOfferInfos.forEach(sellerOfferInfo -> {
            sellerOfferInfoMap.put(sellerOfferInfo.getOfferId(), sellerOfferInfo);
        });

        List<CartItemDetailResponse> cartItemDetailResponses =
                cartItems.stream()
                        .map(cartItem ->
                                cartMapper.toCartItemDetailResponse(
                                        cartItem, sellerOfferInfoMap.get(cartItem.getOfferId())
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

        boolean sellerOfferExists = catalogGrpcClient.sellerOfferExists
                (addCartItemRequest.offerId());

        if (!sellerOfferExists) {
            throw new APIException("Resource Not Found", "Seller Offer Id: " + addCartItemRequest.offerId()
                    + " doesn't exists", HttpStatus.NOT_FOUND
            );

        }

        Optional<CartItem> existingCartItem = cartItemRepository
                .findByCartIdAndOfferId(cart.getId(), addCartItemRequest.offerId());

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
                () -> new APIException("Resource Not Found",
                        "Cart doesn't exists. Add items to the cart first", HttpStatus.NOT_FOUND
                ));

        // cart item
        CartItem existingCartItem = cartItemRepository.findByCartIdAndId(cart.getId(), cartItemId).orElseThrow(
                () -> new APIException("Resource Not Found",
                        "Cart Item doesn't exists.", HttpStatus.NOT_FOUND
                ));

        cartMapper.updateEntity(existingCartItem, updateCartItemRequest);

        return cartMapper.toCartItemResponse(existingCartItem);
    }

    @Transactional
    @Override
    public void removeItem(String customerId, Long cartItemId) {

        // cart
        Long cartId = cartRepository.findCartIdByCustomerId(customerId).orElseThrow(
                () -> new APIException("Resource Not Found",
                        "Cart doesn't exists.", HttpStatus.NOT_FOUND
                ));

        // cart item
        int deletedRowsCount = cartItemRepository.deleteByCartIdAndId(cartId, cartItemId);

        if (deletedRowsCount == 0) {
            throw new APIException("Resource Not Found",
                    "Cart with Cart Item Id: " +
                            cartItemId + " doesn't exists", HttpStatus.NOT_FOUND
            );
        }
    }

    @Transactional
    @Override
    public void clearCart(String customerId) {

        // cart
        Long cartId = cartRepository.findCartIdByCustomerId(customerId).orElseThrow(
                () -> new APIException("Resource Not Found",
                        "Cart doesn't exists", HttpStatus.NOT_FOUND));

        cartItemRepository.deleteAllItemsByCartId(cartId);
    }
}
