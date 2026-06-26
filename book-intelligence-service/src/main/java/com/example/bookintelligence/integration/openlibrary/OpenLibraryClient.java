package com.example.bookintelligence.integration.openlibrary;

import com.example.bookintelligence.config.BookIntelligenceProperties;
import com.example.bookintelligence.dto.ApiDtos.EnrichedBookMetadata;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class OpenLibraryClient {
    private final WebClient webClient;

    public OpenLibraryClient(WebClient.Builder builder, BookIntelligenceProperties properties) {
        this.webClient = builder.baseUrl(properties.external().openLibraryBaseUrl()).build();
    }

    public Optional<EnrichedBookMetadata> findByIsbn(String isbn) {
        try {
            Map<?, ?> response = webClient.get()
                    .uri(uri -> uri.path("/api/books")
                            .queryParam("bibkeys", "ISBN:" + isbn)
                            .queryParam("format", "json")
                            .queryParam("jscmd", "data")
                            .build())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            if (response == null || response.isEmpty()) {
                return Optional.empty();
            }
            Object data = response.get("ISBN:" + isbn);
            if (!(data instanceof Map<?, ?> book)) {
                return Optional.empty();
            }
            return Optional.of(new EnrichedBookMetadata(
                    string(book.get("title")),
                    string(book.get("subtitle")),
                    names(book.get("authors")),
                    name(book.get("publishers")),
                    string(book.get("publish_date")),
                    null,
                    number(book.get("number_of_pages")),
                    string(book.get("notes")),
                    names(book.get("subjects")),
                    cover(book.get("cover")),
                    "Open Library",
                    0.82
            ));
        } catch (RuntimeException ex) {
            return Optional.empty();
        }
    }

    private static String string(Object value) {
        return value == null ? null : value.toString();
    }

    private static Integer number(Object value) {
        return value instanceof Number n ? n.intValue() : null;
    }

    private static String name(Object value) {
        List<String> names = names(value);
        return names.isEmpty() ? null : names.getFirst();
    }

    private static List<String> names(Object value) {
        if (!(value instanceof List<?> list)) {
            return List.of();
        }
        return list.stream()
                .filter(Map.class::isInstance)
                .map(Map.class::cast)
                .map(map -> string(map.get("name")))
                .filter(s -> s != null && !s.isBlank())
                .limit(8)
                .toList();
    }

    private static String cover(Object value) {
        if (value instanceof Map<?, ?> map) {
            Object large = map.get("large");
            Object medium = map.get("medium");
            return string(large != null ? large : medium);
        }
        return null;
    }
}
