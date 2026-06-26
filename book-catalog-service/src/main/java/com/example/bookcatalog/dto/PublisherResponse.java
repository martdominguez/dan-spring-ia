package com.example.bookcatalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Publisher returned by the API")
public record PublisherResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Addison-Wesley") String name,
        @Schema(example = "https://www.pearson.com") String website,
        @Schema(example = "United States") String country) {
}
