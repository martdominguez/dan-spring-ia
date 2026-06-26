package com.example.bookcatalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Tag returned by the API")
public record TagResponse(@Schema(example = "1") Long id, @Schema(example = "Spring") String name) {
}
