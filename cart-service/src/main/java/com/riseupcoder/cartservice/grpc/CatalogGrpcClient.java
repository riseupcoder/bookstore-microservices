package com.riseupcoder.cartservice.grpc;

import com.riseupcoder.catalogservice.grpc.*;
import io.grpc.StatusException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class CatalogGrpcClient {

    private final CatalogServiceGrpc.CatalogServiceBlockingV2Stub stub;

    public CatalogGrpcClient(CatalogServiceGrpc.CatalogServiceBlockingV2Stub stub) {
        this.stub = stub;

        log.info("Catalog gRPC stub successfully injected");
    }

    public boolean sellerOfferExists(Long offerId) {

        OfferExistsRequest offerExistsRequest = OfferExistsRequest.newBuilder()
                .setOfferId(offerId)
                .build();

        try {
            OfferExistsResponse response = stub.offerExists(offerExistsRequest);
            return response.getExists();

        } catch (StatusException ex) {

            log.error("gRPC call to catalog service failed", ex);

            throw new RuntimeException("Unable to communicate with catalog service: " + ex.getMessage());

        }
    }

    public SellerOfferInfo getOfferById(Long offerId) {

        GetOfferByIdRequest getOfferByIdRequest = GetOfferByIdRequest.newBuilder()
                .setOfferId(offerId)
                .build();

        try {
            SellerOfferInfo sellerOfferInfo = stub.getOfferById(getOfferByIdRequest);

            log.info("Received seller info response from gRPC");

            return sellerOfferInfo;

        } catch (StatusException ex) {

            log.error("gRPC call to catalog service failed", ex);

            throw new RuntimeException("Unable to communicate with catalog service: " + ex.getMessage());

        }
    }

    public List<SellerOfferInfo> getOffersByIds(List<Long> offerIds) {

        GetOffersByIdsRequest getOffersByIdsRequest = GetOffersByIdsRequest.newBuilder()
                .addAllOfferIds(offerIds)
                .build();

        try {

            GetOffersByIdsResponse response = stub.getOffersByIds(getOffersByIdsRequest);

            return response.getSellerInfoList();
        } catch (StatusException ex) {

            log.error("gRPC call to catalog service failed", ex);

            throw new RuntimeException("Unable to communicate with catalog service: " + ex.getMessage());
        }
    }
}
