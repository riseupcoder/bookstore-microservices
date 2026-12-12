package com.riseupcoder.catalogservice.grpc;

import com.riseupcoder.catalogservice.exception.ResourceNotFoundException;
import com.riseupcoder.catalogservice.selleroffer.SellerOffer;
import com.riseupcoder.catalogservice.selleroffer.SellerOfferRepository;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import org.springframework.grpc.server.service.GrpcService;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@GrpcService
public class CatalogGrpcService extends CatalogServiceGrpc.CatalogServiceImplBase {

    private final SellerOfferRepository sellerOfferRepository;

    public CatalogGrpcService(SellerOfferRepository sellerOfferRepository) {
        this.sellerOfferRepository = sellerOfferRepository;
    }

    @Transactional(readOnly = true)
    @Override
    public void offerExists(OfferExistsRequest offerExistsRequest,
                            StreamObserver<OfferExistsResponse> responseObserver) {

        boolean offerExists = sellerOfferRepository.existsById(offerExistsRequest.getOfferId());

        OfferExistsResponse response = OfferExistsResponse.newBuilder()
                .setExists(offerExists)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Transactional(readOnly = true)
    @Override
    public void getOfferById(GetOfferByIdRequest getOfferByIdRequest,
                             StreamObserver<SellerOfferInfo> responseObserver
    ) {

        Long offerId = getOfferByIdRequest.getOfferId();

        SellerOffer sellerOffer = sellerOfferRepository.findWithBookById(offerId)
                .orElseThrow(() -> Status.NOT_FOUND
                        .withDescription("Seller offer not found: " + offerId)
                        .asRuntimeException()
                );

        SellerOfferInfo sellerOfferInfo = toSellerOfferInfo(sellerOffer);

        responseObserver.onNext(sellerOfferInfo);
        responseObserver.onCompleted();
    }

    @Transactional(readOnly = true)
    @Override
    public void getOffersByIds(GetOffersByIdsRequest getOffersByIdsRequest,
                               StreamObserver<GetOffersByIdsResponse> responseObserver
    ) {

        if (getOffersByIdsRequest.getOfferIdsCount() == 0) {
            responseObserver.onNext(GetOffersByIdsResponse.getDefaultInstance());

            responseObserver.onCompleted();
            return;
        }

        List<SellerOffer> sellerOffers = sellerOfferRepository
                .findAllWithBooksByIdsIn(getOffersByIdsRequest.getOfferIdsList());

        List<SellerOfferInfo> sellerOfferInfos = sellerOffers.stream()
                .map(this::toSellerOfferInfo)
                .toList();

        GetOffersByIdsResponse getOffersByIdsResponse = GetOffersByIdsResponse.newBuilder()
                .addAllSellerInfo(sellerOfferInfos)
                .build();

        responseObserver.onNext(getOffersByIdsResponse);
        responseObserver.onCompleted();
    }

    public SellerOfferInfo toSellerOfferInfo(SellerOffer sellerOffer) {

        BookInfo bookInfo = BookInfo.newBuilder()
                .setBookId(sellerOffer.getBook().getId())
                .setTitle(sellerOffer.getBook().getTitle())
                .setImageUrl(sellerOffer.getBook().getImageUrl())
                .build();

        return SellerOfferInfo.newBuilder()
                .setOfferId(sellerOffer.getId())
                .setSellerUserId(sellerOffer.getSellerUserId())
                .setPrice(sellerOffer.getPrice().toString())
                .setAvailable(sellerOffer.isAvailable())
                .setBook(bookInfo)
                .build();
    }
}
