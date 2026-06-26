package com.example.bookcatalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "Author returned by the API")
public record AuthorResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Joshua") String firstName,
        @Schema(example = "Bloch") String lastName,
        String biography,
        LocalDate birthDate,
        LocalDate deathDate,
        @Schema(example = "American") String nationality) {
}
