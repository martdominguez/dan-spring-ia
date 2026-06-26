package com.example.bookintelligence.integration.catalog;

import com.example.bookintelligence.config.BookIntelligenceProperties;
import com.example.bookintelligence.dto.ApiDtos.CatalogBook;
import com.example.bookintelligence.exception.BookIntelligenceException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
public class CatalogClient {
    private final WebClient webClient;

    public CatalogClient(WebClient.Builder builder, BookIntelligenceProperties properties) {
        this.webClient = builder.baseUrl(properties.catalog().baseUrl()).build();
    }

    public List<CatalogBook> searchBooks(String query) {
        try {
            CatalogBook[] books = webClient.get()
                    .uri(uri -> uri.path("/api/books").queryParam("q", query).build())
                    .retrieve()
                    .bodyToMono(CatalogBook[].class)
                    .block();
            return books == null ? List.of() : List.of(books);
        } catch (WebClientResponseException ex) {
            throw catalogUnavailable();
        }
    }

    public List<CatalogBook> findPossibleDuplicates(String isbn, String title) {
        String query = isbn == null || isbn.isBlank() ? title : isbn;
        if (query == null || query.isBlank()) {
            return List.of();
        }
        return searchBooks(query);
    }

    public List<CatalogBook> getAllBooksForIntelligence() {
        try {
            CatalogBook[] books = webClient.get()
                    .uri("/api/books")
                    .retrieve()
                    .bodyToMono(CatalogBook[].class)
                    .block();
            return books == null ? List.of() : List.of(books);
        } catch (WebClientResponseException ex) {
            throw catalogUnavailable();
        }
    }

    public CatalogBook findByIsbn(String isbn) {
        try {
            return webClient.get()
                    .uri(uri -> uri.path("/api/books/isbn/{isbn}").build(isbn))
                    .retrieve()
                    .bodyToMono(CatalogBook.class)
                    .block();
        } catch (WebClientResponseException.NotFound ex) {
            return null;
        } catch (WebClientResponseException ex) {
            throw catalogUnavailable();
        }
    }

    private static BookIntelligenceException catalogUnavailable() {
        return new BookIntelligenceException(HttpStatus.BAD_GATEWAY, "Catalog service unavailable", "book-catalog-service could not be reached or returned an error.");
    }
}
