package com.riseupcoder.catalogservice.selleroffer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface SellerOfferRepository extends JpaRepository<SellerOffer, Long> {

    List<SellerOffer> findAllByBook_IdAndAvailableTrue(Long bookId);

    @EntityGraph(attributePaths = "book")
    Page<SellerOffer> findAllBySellerUserId(String sellerUserId, Pageable pageable);

    Optional<SellerOffer> findBySellerUserIdAndId(String sellerUserId, Long offerId);

    @Modifying
    @Query("DELETE FROM SellerOffer so WHERE so.sellerUserId = :sellerUserId AND so.id = :offerId")
    int deleteBySellerUserIdAndId(String sellerUserId, Long offerId);

    @Query("SELECT so FROM SellerOffer so JOIN FETCH so.book where so.id IN :offerIds")
    List<SellerOffer> findAllWithBooksByIdsIn(Collection<Long> offerIds);

    @EntityGraph(attributePaths = "book")
    Optional<SellerOffer> findWithBookById(Long offerId);
}
