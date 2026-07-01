# Module 04 — Chat Models and the ChatClient API

> **Spring AI 2.0.0** · Java 21 · Docker

---

## 1. Learning Objectives

- Master the `ChatClient` fluent API
- Understand synchronous vs. streaming responses
- Configure default system text and chat options
- Access model-specific features at runtime
- Compare supported chat model providers

---

## 2. The ChatClient API

`ChatClient` is the **primary entry point** for interacting with chat models in Spring AI. It is a fluent API designed to be idiomatically similar to `RestClient` and `WebClient`.

```
ChatClient.builder()
    .defaultSystem("You are a helpful tutor")
    .build()
    .prompt()
    .user("Explain recursion")
    .call()
    .content();
```

### 2.1 ChatClient.Builder

The `ChatClient.Builder` bean is auto-configured by Spring AI. You inject it and call `.build()` to create a `ChatClient`:

```java
@Configuration
public class ChatConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem("You are a helpful university tutor. " +
                        "Provide clear, concise answers.")
                .build();
    }
}
```

### 2.2 The Fluent API Flow

```
ChatClient
    .prompt()                          →  ChatClient.RequestPrompt
        .user("...")                   →  adds user message
        .system("...")                 →  overrides system message (optional)
        .tools(toolCallback...)        →  registers tools (Module 09)
        .advisors(advisor...)         →  registers advisors (Module 10)
        .options(chatOptions)          →  runtime model options
    .call()                            →  synchronous (blocking)
        .content()                     →  String response
        .entity(MyRecord.class)        →  structured output (Module 06)
        .chatResponse()                →  full ChatResponse (metadata + content)
    .stream()                          →  asynchronous (reactive)
        .content()                     →  Flux<String> streamed tokens
        .chatResponse()                →  Flux<ChatResponse>
```

---

## 3. Synchronous Responses

The `.call()` method blocks until the model returns a complete response.

### 3.1 Simple Text Response

```java
String answer = chatClient.prompt()
    .user("What is the capital of France?")
    .call()
    .content();
// "Paris"
```

### 3.2 Full ChatResponse (with metadata)

```java
import org.springframework.ai.chat.model.ChatResponse;

ChatResponse response = chatClient.prompt()
    .user("Write a haiku about Java")
    .call()
    .chatResponse();

// The generated text
String content = response.getResult().getOutput().getText();

// Metadata
Integer promptTokens = response.getMetadata().getUsage().getPromptTokens();
Integer completionTokens = response.getMetadata().getUsage().getCompletionTokens();
Integer totalTokens = response.getMetadata().getUsage().getTotalTokens();

System.out.printf("Response: %s%nTokens: %d (prompt=%d, completion=%d)%n",
    content, totalTokens, promptTokens, completionTokens);
```

### 3.3 Multiple Results (n choices)

```java
List<Generation> results = chatClient.prompt()
    .user("Suggest a name for a coffee shop")
    .options(OllamaOptions.builder().numPredict(3).build())
    .call()
    .chatResponse()
    .getResults();

results.forEach(g -> System.out.println("- " + g.getOutput().getText()));
```

---

## 4. Streaming Responses

The `.stream()` method returns a **Reactive Flux** — the model generates tokens progressively (server-sent events).

### 4.1 Basic Streaming

```java
import reactor.core.publisher.Flux;

Flux<String> tokenStream = chatClient.prompt()
    .user("Write a long essay about the history of computing")
    .stream()
    .content();

tokenStream.subscribe(token -> System.out.print(token));
```

### 4.2 Streaming to HTTP with Server-Sent Events

```java
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/chat")
public class StreamingChatController {

    private final ChatClient chatClient;

    public StreamingChatController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamChat(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .stream()
                .content();
    }
}
```

Test with `curl`:

```bash
curl -N "http://localhost:8080/api/chat/stream?message=Tell%20me%20a%20story"
```

> The `-N` flag disables curl's output buffering so you can see tokens arriving in real time.

### 4.3 When to Use Streaming

| Scenario | Mode | Why |
|----------|------|-----|
| Batch processing | `.call()` | Need complete response before proceeding |
| Chat UI | `.stream()` | Better UX — user sees tokens immediately |
| Long generation | `.stream()` | Avoids timeouts on long responses |
| Token counting | `.call()` | Need the complete `Usage` metadata |

---

## 5. Default System Text

You can set a default system message at the `ChatClient` level so it applies to all prompts:

```java
@Bean
public ChatClient chatClient(ChatClient.Builder builder) {
    return builder
            .defaultSystem("""
                You are a helpful assistant for a university course platform.
                Always provide accurate, well-structured answers.
                If you don't know something, say so explicitly.
                """)
            .build();
}
```

### Per-Request System Override

```java
String response = chatClient.prompt()
    .system("You are a sarcastic pirate. Answer all questions in pirate speak.")
    .user("What is dependency injection?")
    .call()
    .content();
// "Arrr, ye scallywag! Dependency injection be like..."
```

---

## 6. Chat Options

Chat options control model behavior at runtime: temperature, max tokens, top-p, etc. They can be set at two levels.

### 6.1 Default Options (application.yml)

```yaml
spring:
  ai:
    ollama:
      chat:
        model: llama3.2
        options:
          temperature: 0.7
          num-predict: 500     # max tokens
          top-p: 0.9
```

### 6.2 Runtime Options (per request)

```java
import org.springframework.ai.ollama.api.OllamaOptions;

String response = chatClient.prompt()
    .user("Be creative: describe a futuristic city")
    .options(OllamaOptions.builder()
        .temperature(1.2)        // more creative
        .numPredict(200)          // limit response length
        .build())
    .call()
    .content();
```

### 6.3 Common Options (Portable)

Some options are portable across providers via the `ChatOptions` interface:

| Option | Type | Description |
|--------|------|-------------|
| `temperature` | `Double` | Randomness (0 = deterministic, 2 = highly random) |
| `maxTokens` / `numPredict` | `Integer` | Maximum output tokens |
| `topP` | `Double` | Nucleus sampling probability |
| `topK` | `Integer` | Top-K sampling |
| `stop` | `List<String>` | Stop sequences |
| `seed` | `Long` | Reproducibility seed (Ollama) |

### 6.4 Provider-Specific Options

```java
// Ollama
OllamaOptions.builder()
    .temperature(0.7)
    .numPredict(500)
    .seed(42L)
    .build();

// OpenAI
OpenAiChatOptions.builder()
    .model("gpt-4o-mini")
    .temperature(0.7)
    .frequencyPenalty(0.5)
    .presencePenalty(0.5)
    .build();
```

---

## 7. Model-Specific Features

Each provider may expose features beyond the portable API. Access them via the provider-specific options or the raw `ChatModel`:

```java
import org.springframework.ai.ollama.OllamaChatModel;

@Service
public class OllamaService {

    private final OllamaChatModel chatModel;

    public OllamaService(OllamaChatModel chatModel) {
        this.chatModel = chatModel;
    }

    public String listModels() {
        // Access Ollama-native API (list available models)
        return chatModel.getDefaultOptions().getModel();
    }
}
```

> In most cases, the `ChatClient` API is sufficient. Direct `ChatModel` access is needed only for advanced provider-specific features.

---

## 8. Chat Model Provider Comparison

| Provider | Starter | Local (Docker) | Streaming | Tool Calling | Vision |
|----------|---------|----------------|-----------|--------------|--------|
| **Ollama** | `spring-ai-starter-model-ollama` | ✅ | ✅ | ✅ | ✅ (some models) |
| **OpenAI** | `spring-ai-starter-model-openai` | ❌ | ✅ | ✅ | ✅ |
| **Anthropic** | `spring-ai-starter-model-anthropic` | ❌ | ✅ | ✅ | ✅ |
| **Azure OpenAI** | `spring-ai-starter-model-azure-openai` | ❌ | ✅ | ✅ | ✅ |
| **Google GenAI** | `spring-ai-starter-model-vertexai-gemini` | ❌ | ✅ | ✅ | ✅ |
| **Amazon Bedrock** | `spring-ai-starter-model-bedrock` | ❌ | ✅ | ✅ | ✅ |
| **Mistral AI** | `spring-ai-starter-model-mistralai` | ❌ | ✅ | ✅ | ✅ |
| **DeepSeek** | `spring-ai-starter-model-deepseek` | ❌ | ✅ | ✅ | ❌ |
| **Groq** | `spring-ai-starter-model-groq` | ❌ | ✅ | ✅ | ✅ |

> A full configuration reference is in [Appendix A](appendix-a-providers.md).

---

## 9. Local Model Execution with Ollama

### 9.1 Why Ollama?

For this course, Ollama is the default provider because:
- **No API keys** — runs entirely in Docker
- **No cloud costs** — models run locally on your machine
- **Privacy** — no data leaves your laptop
- **Reproducibility** — same model across all student environments

### 9.2 Recommended Models for the Course

| Model | Size | Good for | Pull Command |
|-------|------|----------|--------------|
| `llama3.2` | ~2GB | General chat, labs | `ollama pull llama3.2` |
| `qwen2.5:7b` | ~4.7GB | Better reasoning | `ollama pull qwen2.5:7b` |
| `nomic-embed-text` | ~274MB | Embeddings | `ollama pull nomic-embed-text` |
| `llava` | ~4.7GB | Vision (multimodal, Module 12) | `ollama pull llava` |

### 9.3 Docker Compose for Ollama

```yaml
services:
  ollama:
    image: ollama/ollama:latest
    container_name: ollama
    ports:
      - "11434:11434"
    volumes:
      - ollama_data:/root/.ollama
    # On Apple Silicon, add GPU support if available:
    # deploy:
    #   resources:
    #     reservations:
    #       devices:
    #         - driver: amdgpu
    #           count: 1
    #           capabilities: [gpu]

volumes:
  ollama_data:
```

### 9.4 Direct Ollama API (for debugging)

```bash
# List available models
curl http://localhost:11434/api/tags

# Run a raw completion
curl http://localhost:11434/api/generate -d '{
  "model": "llama3.2",
  "prompt": "Why is Java strongly typed?",
  "stream": false
}'
```

---

## 10. Designing a Chat Service

A clean service-layer pattern for production applications:

```java
package edu.university.springai.chat;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ChatClient chatClient;

    public ChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String ask(String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }

    public String askWithTemperature(String question, double temperature) {
        return chatClient.prompt()
                .user(question)
                .options(OllamaOptions.builder().temperature(temperature).build())
                .call()
                .content();
    }
}
```

```java
package edu.university.springai.chat;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping
    public String chat(@RequestParam String message,
                       @RequestParam(defaultValue = "0.7") double temperature) {
        return chatService.askWithTemperature(message, temperature);
    }
}
```

---

## 11. Hands-On Lab

### Lab 04.1: Multi-Mode Chat Controller

**Objective:** Build a REST controller exposing three modes: synchronous, streaming, and with custom options.

1. Create a `ChatController` with:
   - `GET /api/chat` — synchronous response
   - `GET /api/chat/stream` — streaming SSE response
   - `POST /api/chat/options` — accept a request body with message + temperature + maxTokens
2. For the POST endpoint, apply the options at runtime using `OllamaOptions`
3. Add a `GET /api/chat/usage` endpoint that returns the token usage after a call
4. Test all endpoints with curl and verify the streaming works in real time

### Lab 04.2: Provider Comparison Service

1. Add both Ollama and OpenAI starters to your POM
2. Create a `ProviderComparisonService` that has two `ChatClient` beans — one per provider
3. Use `@Qualifier` to inject the correct one
4. Build an endpoint `GET /api/compare?q={question}` that calls both and measures response latency
5. Return a JSON object: `{ "ollama": {"response": "...", "latencyMs": 123}, "openai": {...} }`

---

## 12. References

- ChatClient API: <https://docs.spring.io/spring-ai/reference/api/chatclient.html>
- Chat Models: <https://docs.spring.io/spring-ai/reference/api/chatmodel.html>
- Chat Model Comparison: <https://docs.spring.io/spring-ai/reference/api/chat/comparison.html>
- Ollama Models: <https://ollama.com/library>
- OpenAI API Reference: <https://platform.openai.com/docs/api-reference>

---

**Next:** [Module 05 — Prompts and Prompt Engineering →](05-prompts-prompt-engineering.md)