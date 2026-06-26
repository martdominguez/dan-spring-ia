package com.example.bookintelligence.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "book-intelligence")
public record BookIntelligenceProperties(
        @NotBlank String aiProvider,
        Catalog catalog,
        Http http,
        Upload upload,
        External external
) {
    public record Catalog(@NotBlank String baseUrl) {
    }

    public record Http(Duration connectTimeout, Duration readTimeout) {
    }

    public record Upload(@Positive int maxProbePages) {
    }

    public record External(
            @NotBlank String openLibraryBaseUrl,
            @NotBlank String googleBooksBaseUrl
    ) {
    }
}
