# Module 11 — Chat Memory and Conversation State

> **Spring AI 2.0.0** · Java 21 · Docker

---

## 1. Learning Objectives

- Understand why chat memory is needed
- Use the `ChatMemory` API
- Work with `MessageWindowChatMemory` and token-aware strategies
- Persist memory across restarts (JDBC, Cassandra)
- Build a stateful multi-turn conversational chatbot

---

## 2. The Problem

By default, each `ChatClient` call is **stateless** — the model has no memory of previous interactions:

```
Turn 1: "My name is Alice."
Model:  "Nice to meet you, Alice!"

Turn 2: "What is my name?"
Model:  "I don't know your name."  ← forgot!
```

To have multi-turn conversations, you must maintain a **conversation history** and include it in every prompt. Spring AI provides the `ChatMemory` abstraction for this.

---

## 3. The ChatMemory API

### 3.1 Interface

```java
public interface ChatMemory {

    // Add messages to a conversation
    void add(String conversationId, List<Message> messages);

    // Retrieve messages for a conversation
    List<Message> get(String conversationId);

    // Clear a conversation's history
    void clear(String conversationId);
}
```

### 3.2 InMemoryChatMemory

The simplest implementation — stores messages in a `ConcurrentHashMap`:

```java
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;

ChatMemory memory = new InMemoryChatMemory();
```

> **Warning:** `InMemoryChatMemory` is lost on application restart. Use a persistent implementation for production.

---

## 4. Memory Strategies

### 4.1 MessageWindowChatMemory

Keeps the last N messages (sliding window):

```java
import org.springframework.ai.chat.memory.MessageWindowChatMemory;

ChatMemory memory = MessageWindowChatMemory.builder()
        .maxMessages(20)    // keep last 20 messages
        .build();
```

### 4.2 Token-Based Strategies

Limit by token count rather than message count (important for managing context window budget):

```java
import org.springframework.ai.chat.memory.TokenWindowChatMemory;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;

ChatMemory memory = TokenWindowChatMemory.builder()
        .maxTokens(4000)    // keep up to 4000 tokens of history
        .build();
```

> This ensures the conversation history never exceeds the model's context window. Older messages are evicted as needed.

---

## 5. Integrating Memory with ChatClient

### 5.1 PromptChatMemoryAdvisor

Injects conversation history into the prompt as text:

```java
import org.springframework.ai.chat.client.advisor.PromptChatMemoryAdvisor;

@Bean
public ChatClient chatClient(ChatClient.Builder builder) {
    ChatMemory memory = MessageWindowChatMemory.builder().maxMessages(20).build();

    return builder
            .defaultSystem("You are a helpful, friendly assistant.")
            .defaultAdvisors(PromptChatMemoryAdvisor.builder(memory).build())
            .build();
}
```

### 5.2 Passing a Conversation ID

Each conversation should have a unique ID so memory is isolated between users:

```java
String conversationId = "user-123-session-1";

String answer = chatClient.prompt()
        .user("My name is Alice")
        .advisors(PromptChatMemoryAdvisor.builder(memory)
                .conversationId(conversationId)
                .build())
        .call()
        .content();

// Later in a different turn:
String answer2 = chatClient.prompt()
        .user("What is my name?")
        .advisors(PromptChatMemoryAdvisor.builder(memory)
                .conversationId(conversationId)
                .build())
        .call()
        .content();
// "Your name is Alice."  ← remembers!
```

### 5.3 Configuring Conversation ID via Spec

```java
import org.springframework.ai.chat.client.advisor.api.AdvisedRequest;

String answer = chatClient.prompt()
        .user("What is my name?")
        .advisors(spec -> spec.advisorParam("conversationId", conversationId))
        .call()
        .content();
```

---

## 6. Persistent Memory

### 6.1 JDBC Memory Repository

Store chat memory in a relational database so it survives restarts:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-model-chat-memory-repository-jdbc</artifactId>
</dependency>
```

Docker Compose (we already have PostgreSQL):

```yaml
services:
  postgres:
    image: pgvector/pgvector:pg17
    environment:
      POSTGRES_USER: springai
      POSTGRES_PASSWORD: springai
      POSTGRES_DB: springai
    ports: ["5432:5432"]
    volumes: ["postgres_data:/var/lib/postgresql/data"]
```

Configuration:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/springai
    username: springai
    password: springai
  ai:
    chat:
      memory:
        repository:
          jdbc:
            initialize-schema: true
```

The `JdbcChatMemoryRepository` bean is auto-configured. Use it with memory:

```java
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;

@Bean
public ChatMemory chatMemory(JdbcChatMemoryRepository repository) {
    return MessageWindowChatMemory.builder()
            .chatMemoryRepository(repository)
            .maxMessages(30)
            .build();
}
```

### 6.2 Cassandra Memory Repository

For high-scale, distributed deployments:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-model-chat-memory-repository-cassandra</artifactId>
</dependency>
```

Docker Compose:

```yaml
services:
  cassandra:
    image: cassandra:5
    ports: ["9042:9042"]
    volumes: ["cassandra_data:/var/lib/cassandra"]

volumes:
  cassandra_data:
```

---

## 7. Building a Stateful Chatbot

### 7.1 Full REST Architecture

```java
// ─── Memory Configuration ───
@Configuration
public class MemoryConfig {

    @Bean
    public ChatMemory chatMemory(JdbcChatMemoryRepository repository) {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(repository)
                .maxMessages(20)
                .build();
    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, ChatMemory chatMemory) {
        return builder
                .defaultSystem("""
                    You are a friendly university assistant.
                    Remember details the user shares across the conversation.
                    """)
                .defaultAdvisors(PromptChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }
}
```

```java
// ─── Controller with session management ───
@RestController
@RequestMapping("/api/chat")
public class StatefulChatController {

    private final ChatClient chatClient;

    public StatefulChatController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @PostMapping
    public ChatResponse chat(@RequestHeader("X-Conversation-Id") String conversationId,
                            @RequestBody ChatRequest request) {
        String answer = chatClient.prompt()
                .user(request.message())
                .advisors(spec -> spec.advisorParam("conversationId", conversationId))
                .call()
                .content();

        return new ChatResponse(answer, conversationId);
    }

    @DeleteMapping("/{conversationId}")
    public String clearMemory(@PathVariable String conversationId) {
        // Clear memory for this conversation
        // (requires access to the ChatMemory bean)
        return "Memory cleared for conversation " + conversationId;
    }

    public record ChatRequest(String message) {}
    public record ChatResponse(String answer, String conversationId) {}
}
```

### 7.2 Testing Multi-Turn Conversation

```bash
# Turn 1 — introduce yourself
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -H "X-Conversation-Id: session-001" \
  -d '{"message": "Hi, my name is Martin and I am studying computer science"}'

# Turn 2 — ask a follow-up (must use same conversation ID)
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -H "X-Conversation-Id: session-001" \
  -d '{"message": "What is my name and what do I study?"}'

# Expected: "Your name is Martin and you are studying computer science."

# Different session — model should NOT remember
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -H "X-Conversation-Id: session-002" \
  -d '{"message": "What is my name?"}'

# Expected: "I don't know your name."
```

---

## 8. Memory + RAG + Tools — Combining Everything

```java
@Bean
public ChatClient fullChatClient(ChatClient.Builder builder,
                                  VectorStore vectorStore,
                                  ChatMemory chatMemory,
                                  WeatherTools weatherTools) {
    return builder
            .defaultSystem("""
                You are a university assistant with access to internal documents,
                chat history, and external tools. Use them as needed.
                """)
            .defaultAdvisors(
                    QuestionAnswerAdvisor.builder(vectorStore)
                            .searchRequest(SearchRequest.builder().topK(3).build())
                            .build(),
                    PromptChatMemoryAdvisor.builder(chatMemory).build()
            )
            .defaultTools(weatherTools)
            .build();
}
```

Now the model can:
1. **Remember** what the user said earlier (memory)
2. **Retrieve** relevant documents (RAG)
3. **Call** external APIs (tools)

---

## 9. Memory Management Best Practices

| Practice | Recommendation |
|----------|---------------|
| Conversation ID | Always use a unique ID per user/session |
| Max messages | 20–50 messages for typical chatbots |
| Token limit | Ensure memory + prompt + response < context window |
| Persistence | Use JDBC/Cassandra for production; in-memory for dev/testing |
| Cleanup | Implement a TTL or cleanup job for old conversations |
| Privacy | Don't store sensitive info (PII, secrets) in memory |
| Monitoring | Log memory size and conversation length for cost control |

---

## 10. Hands-On Lab

### Lab 11.1: Persistent Multi-Turn Chatbot

1. Configure JDBC-backed memory with PostgreSQL (Docker)
2. Build a chatbot with `POST /api/chat` (accepts `X-Conversation-Id` header)
3. Demonstrate:
   - Multi-turn conversation within the same session ID
   - Different sessions are isolated
   - Memory survives application restart (stop and restart the Spring app)
4. Add `DELETE /api/chat/{conversationId}` to clear memory
5. Add `GET /api/chat/{conversationId}/history` to view stored messages

### Lab 11.2: Token-Aware Memory

1. Replace `MessageWindowChatMemory` with `TokenWindowChatMemory` (max 2000 tokens)
2. Send 30+ short messages in a conversation
3. Verify that older messages are evicted as new ones are added
4. Compare behavior with `MessageWindowChatMemory(maxMessages=20)`

---

## 11. References

- Chat Memory: <https://docs.spring.io/spring-ai/reference/api/chat-memory.html>
- Memory Repositories: <https://docs.spring.io/spring-ai/reference/api/chat-memory.html>
- ChatClient Memory: <https://docs.spring.io/spring-ai/reference/api/chatclient.html#_chat_memory>

---

**Next:** [Module 12 — Multimodality →](12-multimodality.md)