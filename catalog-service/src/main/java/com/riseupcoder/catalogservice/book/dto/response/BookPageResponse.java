package com.riseupcoder.catalogservice.book.dto.response;

import lombok.Builder;

import java.util.List;

@Builder
public record BookPageResponse(
        List<BookResponse> contents, int page, int pageSize, long totalElements,
        int totalPages, boolean isLastPage
) {
}
