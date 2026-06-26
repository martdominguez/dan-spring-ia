package com.example.bookintelligence.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.bookintelligence.ai.chat.StructuredAiClient;
import com.example.bookintelligence.ai.tagging.TagGenerationService;
import com.example.bookintelligence.dto.ApiDtos.TagRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;

class TagGenerationServiceTest {

    @Test
    void fallsBackWhenAiClientIsUnavailable() {
        ObjectProvider<ChatClient.Builder> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(null);
        StructuredAiClient client = new StructuredAiClient(provider, new ObjectMapper());
        TagGenerationService service = new TagGenerationService(client);

        var response = service.suggestTags(new TagRequest("Spring Boot in Action", "A Java book", List.of(), List.of("Programming"), null));

        assertThat(response.suggestedTags()).contains("programming", "spring");
        assertThat(response.explanation()).contains("Fallback");
    }
}
