package com.riseupcoder.catalogservice.selleroffer;

import com.riseupcoder.catalogservice.selleroffer.dto.request.CreateSellerOfferRequest;
import com.riseupcoder.catalogservice.selleroffer.dto.request.UpdateSellerOfferRequest;
import com.riseupcoder.catalogservice.selleroffer.dto.response.SellerOfferPageResponse;
import com.riseupcoder.catalogservice.selleroffer.dto.response.SellerOfferResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class SellerOfferController {

    private final SellerOfferService sellerOfferService;

    public SellerOfferController(SellerOfferService sellerOfferService) {
        this.sellerOfferService = sellerOfferService;
    }

    @GetMapping("/books/{bookId}/offers")
    public ResponseEntity<List<SellerOfferResponse>> getOffersByBookId(
            @PathVariable(name = "bookId") Long bookId
    ) {

        List<SellerOfferResponse> offersList = sellerOfferService.getOffersByBookId(bookId);

        return ResponseEntity.ok(offersList);
    }

    @PostMapping("/books/{bookId}/offers")
    public ResponseEntity<SellerOfferResponse> createOffer(
            @PathVariable(name = "bookId") Long bookId,
            @Valid @RequestBody CreateSellerOfferRequest createSellerOfferRequest,
            @AuthenticationPrincipal Jwt jwt

    ) {

        SellerOfferResponse createdOffer = sellerOfferService
                .createOffer(jwt.getSubject(), bookId, createSellerOfferRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdOffer);

    }

    @GetMapping("/offers/{offerId}")
    public ResponseEntity<SellerOfferResponse> getOfferById(
            @PathVariable(name = "offerId") Long offerId
    ) {

        SellerOfferResponse offerResponse = sellerOfferService.getOfferById(offerId);

        return ResponseEntity.ok(offerResponse);
    }

    @GetMapping("/offers/me")
    public ResponseEntity<SellerOfferPageResponse> getMyOffers(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @AuthenticationPrincipal Jwt jwt
    ) {
        SellerOfferPageResponse myOffers = sellerOfferService.getMyOffers(page, jwt.getSubject());

        return ResponseEntity.ok(myOffers);
    }

    @PutMapping("/offers/{offerId}")
    public ResponseEntity<SellerOfferResponse> updateOffer(
            @Valid @RequestBody UpdateSellerOfferRequest updateSellerOfferRequest,
            @PathVariable(name = "offerId") Long offerId,
            @AuthenticationPrincipal Jwt jwt
    ) {

        SellerOfferResponse updatedOffer = sellerOfferService.updateOffer(jwt.getSubject(), updateSellerOfferRequest, offerId);

        return ResponseEntity.ok(updatedOffer);
    }

    @DeleteMapping("/offers/{offerId}")
    public ResponseEntity<Void> deleteOffer(
            @PathVariable(name = "offerId") Long offerId,
            @AuthenticationPrincipal Jwt jwt
    ) {

        sellerOfferService.deleteOffer(jwt.getSubject(), offerId);
        return ResponseEntity.noContent().build();
    }
}
