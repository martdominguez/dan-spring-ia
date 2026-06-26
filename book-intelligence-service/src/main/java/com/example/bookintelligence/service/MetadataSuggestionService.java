package com.example.bookintelligence.service;

import com.example.bookintelligence.ai.tagging.TagGenerationService;
import com.example.bookintelligence.dto.ApiDtos.EnrichedBookMetadata;
import com.example.bookintelligence.dto.ApiDtos.MetadataSuggestionResponse;
import com.example.bookintelligence.dto.ApiDtos.PartialMetadataRequest;
import com.example.bookintelligence.dto.ApiDtos.TagRequest;
import com.example.bookintelligence.integration.catalog.CatalogClient;
import com.example.bookintelligence.util.IsbnUtils;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MetadataSuggestionService {
    private final EnrichmentService enrichmentService;
    private final CatalogClient catalogClient;
    private final TagGenerationService tagGenerationService;

    public MetadataSuggestionService(EnrichmentService enrichmentService, CatalogClient catalogClient, TagGenerationService tagGenerationService) {
        this.enrichmentService = enrichmentService;
        this.catalogClient = catalogClient;
        this.tagGenerationService = tagGenerationService;
    }

    public MetadataSuggestionResponse suggest(PartialMetadataRequest request) {
        List<String> warnings = new ArrayList<>();
        EnrichedBookMetadata enriched = null;
        String isbn = request.isbn();
        if (isbn != null && !isbn.isBlank()) {
            isbn = IsbnUtils.normalizeOrThrow(isbn);
            enriched = enrichmentService.enrichByIsbn(isbn);
        }
        EnrichedBookMetadata suggested = merge(request, enriched);
        if (suggested.title() == null) {
            warnings.add("A title could not be confidently suggested.");
        }
        List<String> tags = tagGenerationService.suggestTags(new TagRequest(
                first(suggested.title(), request.title(), "Untitled"),
                suggested.description(),
                suggested.authors(),
                suggested.categories(),
                null
        )).suggestedTags();
        return new MetadataSuggestionResponse(
                suggested,
                catalogClient.findPossibleDuplicates(isbn, suggested.title()),
                suggested.confidenceScore(),
                warnings,
                suggested.categories(),
                tags
        );
    }

    private static EnrichedBookMetadata merge(PartialMetadataRequest request, EnrichedBookMetadata enriched) {
        if (enriched == null) {
            return new EnrichedBookMetadata(request.title(), null, list(request.authors()), request.publisher(), null, null, null, request.description(), list(request.categories()), null, "Input", 0.45);
        }
        return new EnrichedBookMetadata(
                first(enriched.title(), request.title()),
                enriched.subtitle(),
                enriched.authors().isEmpty() ? list(request.authors()) : enriched.authors(),
                first(enriched.publisher(), request.publisher()),
                enriched.publicationDate(),
                enriched.language(),
                enriched.pageCount(),
                first(enriched.description(), request.description()),
                enriched.categories().isEmpty() ? list(request.categories()) : enriched.categories(),
                enriched.coverImageUrl(),
                enriched.source(),
                enriched.confidenceScore()
        );
    }

    private static String first(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) return value;
        }
        return null;
    }

    private static List<String> list(List<String> values) {
        return values == null ? List.of() : values;
    }
}
