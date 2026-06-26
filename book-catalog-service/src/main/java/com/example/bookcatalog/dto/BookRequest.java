package com.example.bookcatalog.dto;

import com.example.bookcatalog.entity.ReadingStatus;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Schema(description = "Book data used to create or update a book")
public record BookRequest(
        @Schema(example = "0134685997", minLength = 10, maxLength = 10) String isbn10,
        @Schema(example = "9780134685991", minLength = 13, maxLength = 13) String isbn13,
        @Schema(example = "Effective Java") @NotBlank(message = "Title is required") String title,
        @Schema(example = "Best Practices for the Java Platform") String subtitle,
        String description,
        @Schema(example = "2018-01-06") LocalDate publicationDate,
        @Schema(example = "3rd") String edition,
        @Schema(example = "English") String language,
        @Positive(message = "Page count must be positive") @Schema(example = "416") Integer pageCount,
        @Schema(example = "1") Long publisherId,
        @ArraySchema(schema = @Schema(example = "1")) Set<Long> authorIds,
        @ArraySchema(schema = @Schema(example = "1")) Set<Long> categoryIds,
        @ArraySchema(schema = @Schema(example = "1")) Set<Long> tagIds,
        @Min(value = 1, message = "Personal rating must be at least 1")
        @Max(value = 5, message = "Personal rating must be at most 5")
        @Schema(example = "5")
        Integer personalRating,
        @Schema(example = "COMPLETED") ReadingStatus readingStatus,
        @Schema(example = "2024-03-12") LocalDate purchaseDate,
        @DecimalMin(value = "0.0", inclusive = false, message = "Purchase price must be positive")
        @Schema(example = "59.99")
        BigDecimal purchasePrice,
        @Schema(example = "Local bookstore") String purchaseLocation,
        String notes,
        @Schema(example = "false") Boolean ebook,
        @Schema(example = "true") Boolean physicalBook,
        @Schema(example = "true") Boolean favorite) {

    @AssertTrue(message = "ISBN-10 must contain exactly 10 characters")
    public boolean isIsbn10Valid() {
        return isbn10 == null || isbn10.isBlank() || isbn10.length() == 10;
    }

    @AssertTrue(message = "ISBN-13 must contain exactly 13 characters")
    public boolean isIsbn13Valid() {
        return isbn13 == null || isbn13.isBlank() || isbn13.length() == 13;
    }

    @AssertTrue(message = "Publication date cannot be in the future")
    public boolean isPublicationDateValid() {
        return publicationDate == null || !publicationDate.isAfter(LocalDate.now());
    }

    @AssertTrue(message = "Purchase date cannot be in the future")
    public boolean isPurchaseDateValid() {
        return purchaseDate == null || !purchaseDate.isAfter(LocalDate.now());
    }
}
