package com.example.bookintelligence.service;

import com.example.bookintelligence.ai.embedding.EmbeddingService;
import com.example.bookintelligence.dto.ApiDtos.BookMatch;
import com.example.bookintelligence.dto.ApiDtos.CatalogBook;
import com.example.bookintelligence.dto.ApiDtos.SemanticSearchResponse;
import com.example.bookintelligence.integration.catalog.CatalogClient;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SemanticSearchService {
    private final CatalogClient catalogClient;
    private final EmbeddingService embeddingService;

    public SemanticSearchService(CatalogClient catalogClient, EmbeddingService embeddingService) {
        this.catalogClient = catalogClient;
        this.embeddingService = embeddingService;
    }

    public SemanticSearchResponse search(String query) {
        float[] queryEmbedding = embeddingService.embed(query);
        List<BookMatch> matches = catalogClient.getAllBooksForIntelligence().stream()
                .map(book -> match(book, queryEmbedding))
                .sorted(Comparator.comparingDouble(BookMatch::relevanceScore).reversed())
                .limit(10)
                .toList();
        return new SemanticSearchResponse(matches);
    }

    private BookMatch match(CatalogBook book, float[] queryEmbedding) {
        double score = embeddingService.cosine(queryEmbedding, embeddingService.embed(book.searchableText()));
        return new BookMatch(book, score, "Compared the query embedding with title, authors, description, categories, and tags.");
    }
}
