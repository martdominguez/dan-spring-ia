package com.example.bookintelligence.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.bookintelligence.ai.embedding.EmbeddingService;
import com.example.bookintelligence.dto.ApiDtos.CatalogBook;
import com.example.bookintelligence.integration.catalog.CatalogClient;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.ObjectProvider;

class SemanticSearchServiceTest {

    @Test
    void ranksCatalogBooksWithFallbackEmbeddings() {
        CatalogClient catalogClient = mock(CatalogClient.class);
        when(catalogClient.getAllBooksForIntelligence()).thenReturn(List.of(
                new CatalogBook("1", "Kubernetes Networking", List.of("A"), null, null, "Pods services ingress", List.of("DevOps"), List.of("kubernetes"), null),
                new CatalogBook("2", "Romantic Poetry", List.of("B"), null, null, "Poems", List.of("Literature"), List.of(), null)
        ));
        ObjectProvider<EmbeddingModel> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(null);
        EmbeddingService embeddingService = new EmbeddingService(provider);

        SemanticSearchService service = new SemanticSearchService(catalogClient, embeddingService);

        assertThat(service.search("kubernetes services").matches().getFirst().book().title())
                .isEqualTo("Kubernetes Networking");
    }
}
