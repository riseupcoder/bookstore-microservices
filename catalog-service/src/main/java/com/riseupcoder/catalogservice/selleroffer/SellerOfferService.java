package com.riseupcoder.catalogservice.selleroffer;

import com.riseupcoder.catalogservice.selleroffer.dto.request.CreateSellerOfferRequest;
import com.riseupcoder.catalogservice.selleroffer.dto.request.UpdateSellerOfferRequest;
import com.riseupcoder.catalogservice.selleroffer.dto.response.SellerOfferPageResponse;
import com.riseupcoder.catalogservice.selleroffer.dto.response.SellerOfferResponse;

import java.util.List;

public interface SellerOfferService {

    SellerOfferResponse createOffer(String sellerUserId, Long bookId, CreateSellerOfferRequest request);

    List<SellerOfferResponse> getOffersByBookId(Long bookId);

    SellerOfferResponse getOfferById(Long offerId);

    SellerOfferPageResponse getMyOffers(int page, String sellerUserId);

    SellerOfferResponse updateOffer(String sellerUserId, UpdateSellerOfferRequest request, Long offerId);

    void deleteOffer(String sellerUserId, Long offerId);

}
