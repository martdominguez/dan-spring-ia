package com.example.bookintelligence.controller;

import com.example.bookintelligence.ai.recommendation.RecommendationService;
import com.example.bookintelligence.ai.summary.SummaryGenerationService;
import com.example.bookintelligence.ai.tagging.TagGenerationService;
import com.example.bookintelligence.dto.ApiDtos.ReadingPlanRequest;
import com.example.bookintelligence.dto.ApiDtos.ReadingPlanResponse;
import com.example.bookintelligence.dto.ApiDtos.RecommendationRequest;
import com.example.bookintelligence.dto.ApiDtos.RecommendationResponse;
import com.example.bookintelligence.dto.ApiDtos.SemanticSearchRequest;
import com.example.bookintelligence.dto.ApiDtos.SemanticSearchResponse;
import com.example.bookintelligence.dto.ApiDtos.SummaryRequest;
import com.example.bookintelligence.dto.ApiDtos.SummaryResponse;
import com.example.bookintelligence.dto.ApiDtos.TagRequest;
import com.example.bookintelligence.dto.ApiDtos.TagResponse;
import com.example.bookintelligence.service.SemanticSearchService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
class AiController {
    private final TagGenerationService tagGenerationService;
    private final SummaryGenerationService summaryGenerationService;
    private final SemanticSearchService semanticSearchService;
    private final RecommendationService recommendationService;

    AiController(TagGenerationService tagGenerationService, SummaryGenerationService summaryGenerationService, SemanticSearchService semanticSearchService, RecommendationService recommendationService) {
        this.tagGenerationService = tagGenerationService;
        this.summaryGenerationService = summaryGenerationService;
        this.semanticSearchService = semanticSearchService;
        this.recommendationService = recommendationService;
    }

    @PostMapping("/tags")
    TagResponse tags(@Valid @RequestBody TagRequest request) {
        return tagGenerationService.suggestTags(request);
    }

    @PostMapping("/summary")
    SummaryResponse summary(@Valid @RequestBody SummaryRequest request) {
        return summaryGenerationService.summarize(request);
    }

    @PostMapping("/semantic-search")
    SemanticSearchResponse semanticSearch(@Valid @RequestBody SemanticSearchRequest request) {
        return semanticSearchService.search(request.query());
    }

    @PostMapping("/recommendations")
    RecommendationResponse recommendations(@Valid @RequestBody RecommendationRequest request) {
        return recommendationService.recommend(request.prompt());
    }

    @PostMapping("/reading-plan")
    ReadingPlanResponse readingPlan(@Valid @RequestBody ReadingPlanRequest request) {
        return recommendationService.readingPlan(request.learningGoal(), request.availableTime(), request.currentKnowledgeLevel(), request.preferredCategories());
    }
}
