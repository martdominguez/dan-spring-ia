package com.example.bookcatalog.dto;

import com.example.bookcatalog.entity.ReadingStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Set;

@Schema(description = "Book returned by the API")
public record BookResponse(
        Long id,
        String isbn10,
        String isbn13,
        String title,
        String subtitle,
        String description,
        LocalDate publicationDate,
        String edition,
        String language,
        Integer pageCount,
        PublisherResponse publisher,
        Set<AuthorResponse> authors,
        Set<CategoryResponse> categories,
        Set<TagResponse> tags,
        Integer personalRating,
        ReadingStatus readingStatus,
        LocalDate purchaseDate,
        BigDecimal purchasePrice,
        String purchaseLocation,
        String notes,
        boolean ebook,
        boolean physicalBook,
        boolean favorite,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}
