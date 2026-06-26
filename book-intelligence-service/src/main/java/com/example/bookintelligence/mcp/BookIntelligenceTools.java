package com.example.bookintelligence.mcp;

import com.example.bookintelligence.ai.recommendation.RecommendationService;
import com.example.bookintelligence.ai.summary.SummaryGenerationService;
import com.example.bookintelligence.ai.tagging.TagGenerationService;
import com.example.bookintelligence.dto.ApiDtos;
import com.example.bookintelligence.integration.catalog.CatalogClient;
import com.example.bookintelligence.service.SemanticSearchService;
import java.util.List;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class BookIntelligenceTools {
    private final CatalogClient catalogClient;
    private final SemanticSearchService semanticSearchService;
    private final RecommendationService recommendationService;
    private final TagGenerationService tagGenerationService;
    private final SummaryGenerationService summaryGenerationService;

    public BookIntelligenceTools(CatalogClient catalogClient, SemanticSearchService semanticSearchService, RecommendationService recommendationService, TagGenerationService tagGenerationService, SummaryGenerationService summaryGenerationService) {
        this.catalogClient = catalogClient;
        this.semanticSearchService = semanticSearchService;
        this.recommendationService = recommendationService;
        this.tagGenerationService = tagGenerationService;
        this.summaryGenerationService = summaryGenerationService;
    }

    @Tool(description = "Search books in the catalog using a natural language query.")
    public ApiDtos.SemanticSearchResponse searchBooks(String query) {
        return semanticSearchService.search(query);
    }

    @Tool(description = "Find a catalog book by ISBN.")
    public ApiDtos.CatalogBook findBookByIsbn(String isbn) {
        return catalogClient.findByIsbn(isbn);
    }

    @Tool(description = "Recommend books from the user's catalog for a prompt.")
    public ApiDtos.RecommendationResponse recommendBooks(String prompt) {
        return recommendationService.recommend(prompt);
    }

    @Tool(description = "Generate a reading plan using only books from the user's catalog.")
    public ApiDtos.ReadingPlanResponse generateReadingPlan(String learningGoal, String availableTime, String currentKnowledgeLevel) {
        return recommendationService.readingPlan(learningGoal, availableTime, currentKnowledgeLevel, List.of());
    }

    @Tool(description = "Suggest normalized catalog tags for book metadata.")
    public ApiDtos.TagResponse suggestTags(String title, String description) {
        return tagGenerationService.suggestTags(new ApiDtos.TagRequest(title, description, List.of(), List.of(), null));
    }

    @Tool(description = "Summarize book metadata into a short summary and key topics.")
    public ApiDtos.SummaryResponse summarizeBookMetadata(String title, String description) {
        return summaryGenerationService.summarize(new ApiDtos.SummaryRequest(title, description, null, null));
    }
}
