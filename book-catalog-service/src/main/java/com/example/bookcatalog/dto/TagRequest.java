package com.example.bookcatalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Tag data used to create or update a tag")
public record TagRequest(@Schema(example = "Spring") @NotBlank(message = "Tag name is required") String name) {
}
