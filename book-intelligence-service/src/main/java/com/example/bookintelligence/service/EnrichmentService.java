package com.example.bookintelligence.service;

import com.example.bookintelligence.dto.ApiDtos.EnrichedBookMetadata;
import com.example.bookintelligence.integration.googlebooks.GoogleBooksClient;
import com.example.bookintelligence.integration.openlibrary.OpenLibraryClient;
import com.example.bookintelligence.util.IsbnUtils;
import java.util.LinkedHashSet;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class EnrichmentService {
    private final OpenLibraryClient openLibraryClient;
    private final GoogleBooksClient googleBooksClient;

    public EnrichmentService(OpenLibraryClient openLibraryClient, GoogleBooksClient googleBooksClient) {
        this.openLibraryClient = openLibraryClient;
        this.googleBooksClient = googleBooksClient;
    }

    public EnrichedBookMetadata enrichByIsbn(String rawIsbn) {
        String isbn = IsbnUtils.normalizeOrThrow(rawIsbn);
        EnrichedBookMetadata open = openLibraryClient.findByIsbn(isbn).orElse(null);
        EnrichedBookMetadata google = googleBooksClient.findByIsbn(isbn).orElse(null);
        if (open == null && google == null) {
            return new EnrichedBookMetadata(null, null, List.of(), null, null, null, null, null, List.of(), null, "No external source", 0.0);
        }
        if (open == null) return google;
        if (google == null) return open;
        return merge(open, google);
    }

    private static EnrichedBookMetadata merge(EnrichedBookMetadata preferred, EnrichedBookMetadata fallback) {
        return new EnrichedBookMetadata(
                first(preferred.title(), fallback.title()),
                first(preferred.subtitle(), fallback.subtitle()),
                mergeLists(preferred.authors(), fallback.authors()),
                first(preferred.publisher(), fallback.publisher()),
                first(preferred.publicationDate(), fallback.publicationDate()),
                first(preferred.language(), fallback.language()),
                preferred.pageCount() != null ? preferred.pageCount() : fallback.pageCount(),
                first(preferred.description(), fallback.description()),
                mergeLists(preferred.categories(), fallback.categories()),
                first(preferred.coverImageUrl(), fallback.coverImageUrl()),
                "Open Library + Google Books",
                Math.min(1.0, Math.max(preferred.confidenceScore(), fallback.confidenceScore()) + 0.1)
        );
    }

    private static String first(String first, String second) {
        return first == null || first.isBlank() ? second : first;
    }

    private static List<String> mergeLists(List<String> first, List<String> second) {
        LinkedHashSet<String> values = new LinkedHashSet<>();
        if (first != null) values.addAll(first);
        if (second != null) values.addAll(second);
        return List.copyOf(values);
    }
}
