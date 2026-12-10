package com.riseupcoder.userservice.seller;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SellerRepository extends JpaRepository<SellerProfile, Long> {

    @Query("SELECT sp FROM SellerProfile sp where sp.userProfile.id = :userId")
    Optional<SellerProfile> findByUserId(String userId);

    @Query(value =
            "SELECT EXISTS (SELECT 1 FROM seller_profile sp WHERE sp.user_id = :userId )",
            nativeQuery = true)
    boolean existsByUserId(@Param("userId") String userId);
}
