package com.example.bookintelligence.controller;

import com.example.bookintelligence.dto.ApiDtos.EnrichedBookMetadata;
import com.example.bookintelligence.service.EnrichmentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/enrichment")
class EnrichmentController {
    private final EnrichmentService enrichmentService;

    EnrichmentController(EnrichmentService enrichmentService) {
        this.enrichmentService = enrichmentService;
    }

    @GetMapping("/isbn/{isbn}")
    EnrichedBookMetadata byIsbn(@PathVariable String isbn) {
        return enrichmentService.enrichByIsbn(isbn);
    }
}
