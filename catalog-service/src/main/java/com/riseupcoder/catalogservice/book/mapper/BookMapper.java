package com.riseupcoder.catalogservice.book.mapper;

import com.riseupcoder.catalogservice.author.Author;
import com.riseupcoder.catalogservice.book.Book;
import com.riseupcoder.catalogservice.category.Category;
import com.riseupcoder.catalogservice.book.dto.request.CreateBookRequest;
import com.riseupcoder.catalogservice.book.dto.request.UpdateBookRequest;
import com.riseupcoder.catalogservice.book.dto.response.BookResponse;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class BookMapper {

    public BookResponse toDto(Book book) {

        Set<BookResponse.AuthorSummary> authors = new HashSet<>();

        for (Author author : book.getAuthors()) {
            authors.add(
                    new BookResponse.AuthorSummary(author.getId(), author.getName())
            );
        }

        Set<BookResponse.CategorySummary> categories = new HashSet<>();

        for (Category category : book.getCategories()) {
            categories.add(
                    new BookResponse.CategorySummary(category.getId(), category.getName())
            );
        }

        return new BookResponse(book.getId(), book.getIsbn(), book.getTitle(),
                book.getDescription(), book.getImageUrl(), book.getPrice(),
                categories, authors
        );
    }

    public Book toEntity(CreateBookRequest request) {

        Book book = new Book();

        book.setIsbn(request.isbn());
        book.setTitle(request.title());
        book.setDescription(request.description());
        book.setImageUrl(request.imageUrl());
        book.setPrice(request.price());

        return book;
    }

    public void updateEntity(UpdateBookRequest request, Book existingBook) {

        existingBook.setIsbn(request.isbn());
        existingBook.setTitle(request.title());
        existingBook.setDescription(request.description());
        existingBook.setImageUrl(request.imageUrl());
        existingBook.setPrice(request.price());
    }
}
