package com.riseupcoder.catalogservice.book;

import com.riseupcoder.catalogservice.dto.request.CreateBookRequest;
import com.riseupcoder.catalogservice.dto.response.BookPageResponse;
import com.riseupcoder.catalogservice.dto.response.BookResponse;
import jakarta.validation.Valid;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/books")
    public ResponseEntity<BookPageResponse> getBooks(
            @RequestParam(name = "page", defaultValue = "0") int page
    ) {

        BookPageResponse books = bookService.getBooks(page);
        return ResponseEntity.ok(books);
    }

    @GetMapping("/books/{bookId}")
    public ResponseEntity<BookResponse> getBookById(
          @PathVariable(name = "bookId") Long bookId
    ) {
        BookResponse book = bookService.getBookById(bookId);
        return ResponseEntity.ok(book);
    }

    @PostMapping("/books")
    public ResponseEntity<BookResponse> createBook(
           @Valid @RequestBody CreateBookRequest request
    ) {
        BookResponse savedBook = bookService.createBook(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedBook);
    }
}
