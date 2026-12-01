package com.riseupcoder.cartservice.cart;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByCustomerId(String customerId);

    @Query("SELECT c.id FROM Cart c WHERE c.customerId = :customerId")
    Optional<Long> findCartIdByCustomerId(@Param("customerId") String customerId);
}
