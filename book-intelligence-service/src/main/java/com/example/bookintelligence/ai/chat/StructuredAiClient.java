package com.example.bookintelligence.ai.chat;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.Optional;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
public class StructuredAiClient {
    private final ObjectProvider<ChatClient.Builder> chatClientBuilder;
    private final ObjectMapper objectMapper;

    public StructuredAiClient(ObjectProvider<ChatClient.Builder> chatClientBuilder, ObjectMapper objectMapper) {
        this.chatClientBuilder = chatClientBuilder;
        this.objectMapper = objectMapper;
    }

    public Optional<Map<String, Object>> askForJson(String system, String user) {
        ChatClient.Builder builder = chatClientBuilder.getIfAvailable();
        if (builder == null) {
            return Optional.empty();
        }
        try {
            String content = builder.build()
                    .prompt()
                    .system(system)
                    .user(user + "\nReturn only valid JSON. Do not wrap it in Markdown.")
                    .call()
                    .content();
            return Optional.of(objectMapper.readValue(extractJson(content), new TypeReference<>() {
            }));
        } catch (RuntimeException | java.io.IOException ex) {
            return Optional.empty();
        }
    }

    private static String extractJson(String content) {
        if (content == null) {
            return "{}";
        }
        int start = content.indexOf('{');
        int end = content.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return content.substring(start, end + 1);
        }
        return content;
    }
}
