package com.example.bookcatalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;

@Schema(description = "Publisher data used to create or update a publisher")
public record PublisherRequest(
        @Schema(example = "Addison-Wesley") @NotBlank(message = "Publisher name is required") String name,
        @Schema(example = "https://www.pearson.com") @URL(message = "Website must be a valid URL") String website,
        @Schema(example = "United States") String country) {
}
