package com.example.bookintelligence.integration.googlebooks;

import com.example.bookintelligence.config.BookIntelligenceProperties;
import com.example.bookintelligence.dto.ApiDtos.EnrichedBookMetadata;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class GoogleBooksClient {
    private final WebClient webClient;

    public GoogleBooksClient(WebClient.Builder builder, BookIntelligenceProperties properties) {
        this.webClient = builder.baseUrl(properties.external().googleBooksBaseUrl()).build();
    }

    public Optional<EnrichedBookMetadata> findByIsbn(String isbn) {
        try {
            Map<?, ?> response = webClient.get()
                    .uri(uri -> uri.path("/volumes").queryParam("q", "isbn:" + isbn).build())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            Object items = response == null ? null : response.get("items");
            if (!(items instanceof List<?> list) || list.isEmpty() || !(list.getFirst() instanceof Map<?, ?> first)) {
                return Optional.empty();
            }
            Object volumeInfo = first.get("volumeInfo");
            if (!(volumeInfo instanceof Map<?, ?> book)) {
                return Optional.empty();
            }
            return Optional.of(new EnrichedBookMetadata(
                    string(book.get("title")),
                    string(book.get("subtitle")),
                    stringList(book.get("authors")),
                    string(book.get("publisher")),
                    string(book.get("publishedDate")),
                    string(book.get("language")),
                    number(book.get("pageCount")),
                    string(book.get("description")),
                    stringList(book.get("categories")),
                    image(book.get("imageLinks")),
                    "Google Books",
                    0.78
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

    private static List<String> stringList(Object value) {
        if (!(value instanceof List<?> list)) {
            return List.of();
        }
        return list.stream().map(Object::toString).filter(s -> !s.isBlank()).toList();
    }

    private static String image(Object value) {
        if (value instanceof Map<?, ?> map) {
            Object thumbnail = map.get("thumbnail");
            return string(thumbnail);
        }
        return null;
    }
}
