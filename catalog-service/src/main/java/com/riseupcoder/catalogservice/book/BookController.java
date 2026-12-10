package com.riseupcoder.catalogservice.book;

import com.riseupcoder.catalogservice.book.dto.request.CreateBookRequest;
import com.riseupcoder.catalogservice.book.dto.request.UpdateBookRequest;
import com.riseupcoder.catalogservice.book.dto.response.BookPageResponse;
import com.riseupcoder.catalogservice.book.dto.response.BookResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/books")
    public ResponseEntity<BookResponse> createBook(
           @Valid @RequestBody CreateBookRequest request
    ) {
        BookResponse savedBook = bookService.createBook(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedBook);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/books/{bookId}")
    public ResponseEntity<BookResponse> updateBook(
            @Valid @RequestBody UpdateBookRequest request,
            @PathVariable(name = "bookId") Long bookId
    ) {
        BookResponse updatedBook = bookService.updateBook(bookId, request);
        return ResponseEntity.ok(updatedBook);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/books/{bookId}")
    public ResponseEntity<Void> deleteBook(@PathVariable(name = "bookId") Long bookId) {
        bookService.deleteBook(bookId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
