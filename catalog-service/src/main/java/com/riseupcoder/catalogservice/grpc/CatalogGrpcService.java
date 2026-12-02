package com.riseupcoder.catalogservice.grpc;

import com.riseupcoder.catalogservice.book.Book;
import com.riseupcoder.catalogservice.book.BookRepository;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import org.springframework.grpc.server.service.GrpcService;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@GrpcService
public class CatalogGrpcService extends CatalogServiceGrpc.CatalogServiceImplBase {

    private final BookRepository bookRepository;

    public CatalogGrpcService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public void checkBookExists(CheckBookExistsRequest request,
            StreamObserver<CheckBookExistsResponse> responseObserver
    ) {

        log.info("checkBookExists request received: {}", request.getBookId());

        boolean isBookExists = bookRepository.existsById(request.getBookId());

        CheckBookExistsResponse response = CheckBookExistsResponse
                .newBuilder()
                .setExists(isBookExists)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getBooksByIds(GetBooksByIdsRequest request,
            StreamObserver<GetBooksByIdsResponse> responseObserver
    ) {

        List<Book> bookList = bookRepository.findAllById(request.getBookIdsList());

        List<BookInfo> bookInfos = new ArrayList<>();

        bookList.forEach(book -> {

            BookInfo bookInfo = BookInfo
                    .newBuilder()
                    .setId(book.getId())
                    .setTitle(book.getTitle())
                    .setPrice(book.getPrice().toString())
                    .build();

            bookInfos.add(bookInfo);
        });

        GetBooksByIdsResponse response = GetBooksByIdsResponse
                .newBuilder()
                .addAllBooks(bookInfos)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
