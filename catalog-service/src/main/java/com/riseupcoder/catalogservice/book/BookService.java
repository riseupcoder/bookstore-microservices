package com.riseupcoder.catalogservice.book;


import com.riseupcoder.catalogservice.dto.request.CreateBookRequest;
import com.riseupcoder.catalogservice.dto.response.BookPageResponse;
import com.riseupcoder.catalogservice.dto.response.BookResponse;

public interface BookService {

    BookResponse createBook(CreateBookRequest request);

    BookResponse getBookById(Long bookId);

    BookPageResponse getBooks(int page);
}