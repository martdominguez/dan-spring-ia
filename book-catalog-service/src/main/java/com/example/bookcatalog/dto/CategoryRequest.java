package com.example.bookcatalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Category data used to create or update a category")
public record CategoryRequest(
        @Schema(example = "Software Engineering") @NotBlank(message = "Category name is required") String name,
        @Schema(example = "Books about software design, delivery, and maintainability.") String description) {
}
