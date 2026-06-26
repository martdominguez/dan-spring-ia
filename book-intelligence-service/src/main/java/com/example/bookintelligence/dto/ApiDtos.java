package com.example.bookintelligence.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Map;

public final class ApiDtos {
    private ApiDtos() {
    }

    public record MetadataExtractionResponse(
            String title,
            List<String> authors,
            String publisher,
            String language,
            String isbn10,
            String isbn13,
            Integer pageCount,
            String format,
            double confidenceScore,
            List<String> warnings
    ) {
    }

    public record EnrichedBookMetadata(
            String title,
            String subtitle,
            List<String> authors,
            String publisher,
            String publicationDate,
            String language,
            Integer pageCount,
            String description,
            List<String> categories,
            String coverImageUrl,
            String source,
            double confidenceScore
    ) {
    }

    public record PartialMetadataRequest(
            String isbn,
            String title,
            List<String> authors,
            String publisher,
            String description,
            List<String> categories
    ) {
    }

    public record MetadataSuggestionResponse(
            EnrichedBookMetadata suggestedMetadata,
            List<CatalogBook> possibleDuplicates,
            double confidenceScore,
            List<String> warnings,
            List<String> suggestedCategories,
            List<String> suggestedTags
    ) {
    }

    public record TagRequest(
            @NotBlank String title,
            String description,
            List<String> authors,
            List<String> categories,
            String extractedText
    ) {
    }

    public record TagResponse(List<String> suggestedTags, String explanation) {
    }

    public record SummaryRequest(
            @NotBlank String title,
            String description,
            String extractedText,
            String notes
    ) {
    }

    public record SummaryResponse(
            String shortSummary,
            List<String> keyTopics,
            String difficultyLevel,
            String recommendedAudience
    ) {
    }

    public record SemanticSearchRequest(@NotBlank String query) {
    }

    public record SemanticSearchResponse(List<BookMatch> matches) {
    }

    public record RecommendationRequest(@NotBlank String prompt) {
    }

    public record RecommendationResponse(List<BookRecommendation> recommendations, List<String> suggestedReadingOrder) {
    }

    public record ReadingPlanRequest(
            @NotBlank String learningGoal,
            String availableTime,
            String currentKnowledgeLevel,
            List<String> preferredCategories
    ) {
    }

    public record ReadingPlanResponse(List<ReadingPlanStep> steps, List<String> weeklyPlan) {
    }

    public record CatalogBook(
            String id,
            String title,
            List<String> authors,
            String isbn10,
            String isbn13,
            String description,
            List<String> categories,
            List<String> tags,
            Double rating
    ) {
        public String searchableText() {
            return String.join(" ",
                    nullToEmpty(title),
                    String.join(" ", listOrEmpty(authors)),
                    nullToEmpty(description),
                    String.join(" ", listOrEmpty(categories)),
                    String.join(" ", listOrEmpty(tags)));
        }
    }

    public record BookMatch(CatalogBook book, double relevanceScore, String explanation) {
    }

    public record BookRecommendation(CatalogBook book, String reason) {
    }

    public record ReadingPlanStep(CatalogBook book, String reason, String suggestedChaptersOrSections) {
    }

    public record CatalogSearchResponse(List<CatalogBook> books) {
    }

    public record AiJsonResponse(Map<String, Object> values) {
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static List<String> listOrEmpty(List<String> value) {
        return value == null ? List.of() : value;
    }
}
