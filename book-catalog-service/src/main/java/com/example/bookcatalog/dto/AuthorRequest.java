package com.example.bookcatalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Schema(description = "Author data used to create or update an author")
public record AuthorRequest(
        @Schema(example = "Joshua") @NotBlank(message = "First name is required") String firstName,
        @Schema(example = "Bloch") @NotBlank(message = "Last name is required") String lastName,
        @Schema(example = "Software engineer and author of Effective Java.") String biography,
        @Schema(example = "1961-08-28") LocalDate birthDate,
        @Schema(example = "2099-01-01") LocalDate deathDate,
        @Schema(example = "American") String nationality) {

    @AssertTrue(message = "Death date must be after birth date")
    public boolean isDeathDateAfterBirthDate() {
        return birthDate == null || deathDate == null || deathDate.isAfter(birthDate);
    }
}
