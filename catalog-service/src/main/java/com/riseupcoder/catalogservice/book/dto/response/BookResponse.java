package com.riseupcoder.catalogservice.book.dto.response;

import java.math.BigDecimal;
import java.util.Set;

public record BookResponse(
        Long id,
        String isbn,
        String title,
        String description,
        String imageUrl,
//        BigDecimal price,
        Set<BookResponse.CategorySummary> categories,
        Set<BookResponse.AuthorSummary> authors
) {

    public record CategorySummary(
            Long id,
            String name
    ) {
    }

    public record AuthorSummary(
            Long id,
            String name
    ) {
    }
}