package com.example.bookcatalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Category returned by the API")
public record CategoryResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Software Engineering") String name,
        String description) {
}
