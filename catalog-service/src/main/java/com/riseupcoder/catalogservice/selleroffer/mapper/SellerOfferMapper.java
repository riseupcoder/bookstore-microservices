package com.riseupcoder.catalogservice.selleroffer.mapper;

import com.riseupcoder.catalogservice.selleroffer.SellerOffer;
import com.riseupcoder.catalogservice.selleroffer.dto.request.CreateSellerOfferRequest;
import com.riseupcoder.catalogservice.selleroffer.dto.request.UpdateSellerOfferRequest;
import com.riseupcoder.catalogservice.selleroffer.dto.response.SellerOfferResponse;
import org.springframework.stereotype.Component;

@Component
public class SellerOfferMapper {

    public SellerOffer toSellerOffer(CreateSellerOfferRequest sellerOfferRequest) {

        SellerOffer sellerOffer = new SellerOffer();

        sellerOffer.setPrice(sellerOfferRequest.price());
        sellerOffer.setAvailable(sellerOfferRequest.available());

        return sellerOffer;
    }

    public SellerOfferResponse toSellerOfferResponse(SellerOffer sellerOffer) {

        SellerOfferResponse.BookSummary bookSummary = new SellerOfferResponse.BookSummary(
                sellerOffer.getBook().getId(),
                sellerOffer.getBook().getTitle(),
                sellerOffer.getBook().getImageUrl()
        );

        return SellerOfferResponse.builder()
                .id(sellerOffer.getId())
                .price(sellerOffer.getPrice())
                .sellerUserId(sellerOffer.getSellerUserId())
                .available(sellerOffer.isAvailable())
                .book(bookSummary)
                .build();
    }

    public void updateEntity(UpdateSellerOfferRequest request, SellerOffer sellerOffer) {
        sellerOffer.setPrice(request.price());
        sellerOffer.setAvailable(request.available());
    }
}
