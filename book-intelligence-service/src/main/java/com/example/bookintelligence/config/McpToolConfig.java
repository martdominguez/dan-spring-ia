package com.example.bookintelligence.config;

import com.example.bookintelligence.mcp.BookIntelligenceTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class McpToolConfig {

    @Bean
    ToolCallbackProvider bookIntelligenceToolCallbacks(BookIntelligenceTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}
