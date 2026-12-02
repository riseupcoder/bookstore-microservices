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

    public boolean bookExists(Long bookId) {

        CheckBookExistsRequest checkBookExistsRequest = CheckBookExistsRequest
                .newBuilder()
                .setBookId(bookId)
                .build();

        try {
            CheckBookExistsResponse response = stub.checkBookExists(checkBookExistsRequest);

            log.info("Received response from catalog service: {}", response.getExists());

            return response.getExists();

        } catch (StatusException ex) {
            log.error("gRPC call to catalog-service failed", ex);

            throw new RuntimeException("Unable to communicate with catalog-service", ex);
        }
    }

    public List<BookInfo> getBooksById(List<Long> bookIds) {

        GetBooksByIdsRequest request = GetBooksByIdsRequest
                .newBuilder()
                .addAllBookIds(bookIds)
                .build();

        try {

            GetBooksByIdsResponse response = stub
                    .getBooksByIds(request);

            log.info("Received response from catalog gRPC service: {}", response.getBooksList());

            return response.getBooksList();

        } catch (StatusException ex) {

            log.error("gRPC call to catalog-service failed", ex);

            throw new RuntimeException("Unable to communicate with catalog-service", ex);
        }
    }
}
