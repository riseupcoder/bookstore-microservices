package com.riseupcoder.catalogservice.book;


import com.riseupcoder.catalogservice.book.dto.request.CreateBookRequest;
import com.riseupcoder.catalogservice.book.dto.request.UpdateBookRequest;
import com.riseupcoder.catalogservice.book.dto.response.BookPageResponse;
import com.riseupcoder.catalogservice.book.dto.response.BookResponse;

public interface BookService {

    BookResponse createBook(CreateBookRequest request);

    BookResponse getBookById(Long bookId);

    BookPageResponse getBooks(int page);

    BookResponse updateBook(Long bookId, UpdateBookRequest request);

    void deleteBook(Long bookId);
}