package com.riseupcoder.cartservice.cart;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    @Query("SELECT ci FROM CartItem ci WHERE ci.cart.customerId = :customerId")
    List<CartItem> findAllByCustomerId(@Param("customerId") String customerId);

    @Query("SELECT ci FROM CartItem ci WHERE ci.cart.id = :cartId AND ci.bookId = :bookId")
    Optional<CartItem> findByCartIdAndBookId(@Param("cartId") Long cartId, @Param("bookId") Long bookId);

    @Query("SELECT ci FROM CartItem ci WHERE ci.cart.id = :cartId AND ci.id = :cartItemId")
    Optional<CartItem> findByCartIdAndCartItemId(@Param("cartId") Long cartId, @Param("cartItemId") Long cartItemId);

    @Modifying
    @Query("DELETE FROM CartItem ci WHERE ci.cart.id = :cartId AND ci.id = :cartItemId")
    int deleteByCartIdAndId(@Param("cartId") Long cartId,
            @Param("cartItemId") Long cartItemId
    );

    @Modifying
    @Query("DELETE FROM CartItem ci WHERE ci.cart.id = :cartId")
    void deleteAllItemsByCartId(@Param("cartId") Long cartId);
}