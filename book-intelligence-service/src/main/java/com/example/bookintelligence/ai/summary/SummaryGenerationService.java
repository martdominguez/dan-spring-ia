package com.example.bookintelligence.ai.summary;

import com.example.bookintelligence.ai.chat.StructuredAiClient;
import com.example.bookintelligence.dto.ApiDtos.SummaryRequest;
import com.example.bookintelligence.dto.ApiDtos.SummaryResponse;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class SummaryGenerationService {
    private final StructuredAiClient aiClient;

    public SummaryGenerationService(StructuredAiClient aiClient) {
        this.aiClient = aiClient;
    }

    public SummaryResponse summarize(SummaryRequest request) {
        String system = """
                You summarize book metadata for a personal educational library.
                Be factual, do not invent content, and use the provided text only.
                JSON schema: {"shortSummary":"...","keyTopics":["..."],"difficultyLevel":"beginner|intermediate|advanced|unknown","recommendedAudience":"..."}.
                """;
        String user = "Title: %s\nDescription: %s\nExtracted text: %s\nNotes: %s"
                .formatted(request.title(), request.description(), limit(request.extractedText()), request.notes());
        return aiClient.askForJson(system, user)
                .map(this::toResponse)
                .orElseGet(() -> new SummaryResponse(
                        fallbackSummary(request),
                        List.of(),
                        "unknown",
                        "Readers interested in " + request.title()
                ));
    }

    private SummaryResponse toResponse(Map<String, Object> values) {
        return new SummaryResponse(
                String.valueOf(values.getOrDefault("shortSummary", "")),
                asStringList(values.get("keyTopics")),
                String.valueOf(values.getOrDefault("difficultyLevel", "unknown")),
                String.valueOf(values.getOrDefault("recommendedAudience", ""))
        );
    }

    private static String fallbackSummary(SummaryRequest request) {
        if (request.description() != null && !request.description().isBlank()) {
            return request.description().length() > 500 ? request.description().substring(0, 500) : request.description();
        }
        return "No AI summary is available. Add a description or configure an AI provider.";
    }

    private static String limit(String value) {
        if (value == null) return "";
        return value.length() > 6000 ? value.substring(0, 6000) : value;
    }

    private static List<String> asStringList(Object value) {
        if (!(value instanceof List<?> list)) return List.of();
        return list.stream().map(Object::toString).filter(s -> !s.isBlank()).toList();
    }
}
