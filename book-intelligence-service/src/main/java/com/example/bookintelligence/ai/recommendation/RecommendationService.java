package com.example.bookintelligence.ai.recommendation;

import com.example.bookintelligence.dto.ApiDtos.BookRecommendation;
import com.example.bookintelligence.dto.ApiDtos.CatalogBook;
import com.example.bookintelligence.dto.ApiDtos.RecommendationResponse;
import com.example.bookintelligence.dto.ApiDtos.ReadingPlanResponse;
import com.example.bookintelligence.dto.ApiDtos.ReadingPlanStep;
import com.example.bookintelligence.integration.catalog.CatalogClient;
import com.example.bookintelligence.service.SemanticSearchService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class RecommendationService {
    private final CatalogClient catalogClient;
    private final SemanticSearchService semanticSearchService;

    public RecommendationService(CatalogClient catalogClient, SemanticSearchService semanticSearchService) {
        this.catalogClient = catalogClient;
        this.semanticSearchService = semanticSearchService;
    }

    public RecommendationResponse recommend(String prompt) {
        List<BookRecommendation> recommendations = semanticSearchService.search(prompt).matches().stream()
                .filter(match -> match.relevanceScore() > 0)
                .limit(5)
                .map(match -> new BookRecommendation(match.book(), "This book is semantically close to the request: " + prompt))
                .toList();
        return new RecommendationResponse(recommendations, recommendations.stream().map(r -> r.book().title()).toList());
    }

    public ReadingPlanResponse readingPlan(String learningGoal, String availableTime, String level, List<String> preferredCategories) {
        String query = String.join(" ", learningGoal, nullToEmpty(level), preferredCategories == null ? "" : String.join(" ", preferredCategories));
        List<ReadingPlanStep> steps = semanticSearchService.search(query).matches().stream()
                .limit(6)
                .map(match -> new ReadingPlanStep(match.book(), "Selected from the catalog because it matches the learning goal.", "Use the table of contents to prioritize chapters related to: " + learningGoal))
                .toList();
        List<String> weeks = steps.isEmpty()
                ? List.of("No matching catalog books were found.")
                : java.util.stream.IntStream.range(0, steps.size())
                .mapToObj(i -> "Week " + (i + 1) + ": " + steps.get(i).book().title())
                .toList();
        return new ReadingPlanResponse(steps, weeks);
    }

    public CatalogBook findByIsbn(String isbn) {
        return catalogClient.findByIsbn(isbn);
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
