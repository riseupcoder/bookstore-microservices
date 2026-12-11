package com.riseupcoder.catalogservice.book.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Set;

public record CreateBookRequest(

        @NotBlank(message = "ISBN must not be blank")
        String isbn,

        @NotBlank(message = "Title must not be blank")
        @Size(max = 255, message = "Title must not exceed 255 characters")
        String title,

        @NotBlank(message = "Description must not be blank")
        String description,

        @NotBlank(message = "Image URL must not be blank")
        String imageUrl,

//        @NotNull(message = "Price is required")
//        @DecimalMin(value = "0.01", message = "Price must be greater than zero")
//        @Digits(
//                integer = 8,
//                fraction = 2,
//                message = "Price must have at most 8 integer digits and 2 decimal places"
//        )
//        BigDecimal price,

        @NotEmpty(message = "At least one author must be provided")
        Set<@NotNull @Positive Long> authorIds,

        @NotEmpty(message = "At least one category must be provided")
        Set<@NotNull @Positive Long> categoryIds

) {
}