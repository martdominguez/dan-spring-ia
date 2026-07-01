# Module 10 — Advisors API

> **Spring AI 2.0.0** · Java 21 · Docker

---

## 1. Learning Objectives

- Understand the Advisor pattern for request/response interception
- Use built-in advisors (`QuestionAnswerAdvisor`, `SafeGuardAdvisor`)
- Understand recursive advisors
- Create custom advisors
- Apply the chain of responsibility pattern

---

## 2. What Are Advisors?

**Advisors** are Spring AI's mechanism for encapsulating recurring GenAI patterns. They intercept and transform the data sent to and received from language models — similar to **middleware** in web frameworks or **filter chains** in Spring MVC.

### 2.1 Why Advisors?

Without advisors, cross-cutting concerns (RAG retrieval, memory, guardrails, logging) would be duplicated across every `ChatClient` call. Advisors let you:

- **Pre-process** the prompt before it reaches the model (e.g., augment with retrieved docs)
- **Post-process** the response after the model returns (e.g., filter sensitive content)
- **Inject state** (e.g., conversation history)
- **Enforce policies** (e.g., block harmful content, limit tokens)

### 2.2 The Advisor Flow

```
User Prompt
    │
    ▼
┌──────────────────┐
│  AdvisorChain     │  ┌─────────────────────────────────────────────┐
│                  │  │  1. QuestionAnswerAdvisor                     │
│  Request ────────│──│     → modifies prompt (adds retrieved docs)  │
│                  │  │                                              │
│                  │  │  2. memoryChatAdvisor                         │
│                  │  │     → modifies prompt (adds chat history)    │
│                  │  │                                              │
│  Model ←─────────│──│     [Model generates response]              │
│                  │  │                                              │
│  Response ───────│──│  2. memoryChatAdvisor                         │
│                  │  │     → stores response in memory             │
│                  │  │                                              │
│                  │  │  1. QuestionAnswerAdvisor                     │
│                  │  │     → (no-op or augment stream)              │
└──────────────────┘  └─────────────────────────────────────────────┘
    │
    ▼
Final Response
```

---

## 3. The Advisor Interface

```java
public interface Advisor {

    // Called before the model is invoked (request phase)
    default AdvisedRequest before(AdvisedRequest request, AdvisedResponse advisorView) {
        return request;
    }

    // Called after the model returns (response phase)
    default AdvisedResponse after(AdvisedResponse response, AdvisedRequest advisorRequest) {
        return response;
    }

    // Advisor name (for identification)
    String getName();

    // Order in the chain (lower = runs first on request, last on response)
    int getOrder();
}
```

### Key Concepts

| Concept | Description |
|---------|-------------|
| `before` | Modify the prompt/request before it reaches the model |
| `after` | Modify the response after the model returns |
| `getName` | Unique identifier for the advisor |
| `getOrder` | Controls ordering; lower number = higher priority on request path |

---

## 4. Built-in Advisors

### 4.1 QuestionAnswerAdvisor (RAG)

We covered this in [Module 08](08-rag.md). It automatically retrieves relevant documents from the vector store and injects them into the prompt.

```java
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;

QuestionAnswerAdvisor ragAdvisor = QuestionAnswerAdvisor.builder(vectorStore)
        .searchRequest(SearchRequest.builder().topK(5).build())
        .build();
```

### 4.2 PromptChatMemoryAdvisor

Injects conversation history into the prompt so the model has context from prior turns:

```java
import org.springframework.ai.chat.client.advisor.PromptChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;

ChatMemory chatMemory = new InMemoryChatMemory();
PromptChatMemoryAdvisor memoryAdvisor = PromptChatMemoryAdvisor.builder(chatMemory)
        .conversationId("session-123")
        .build();
```

> See [Module 11](11-chat-memory.md) for full memory coverage.

### 4.3 SafeGuardAdvisor

Blocks sensitive content in the prompt or response using keyword matching:

```java
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;

SafeGuardAdvisor guard = SafeGuardAdvisor.builder()
        .addProvideKeywords("password", "credit card", "SSN", "secret")
        .build();
```

When any of these keywords appear, the advisor intercepts and returns a safe message instead.

### 4.4 Summary Table

| Advisor | Phase | Purpose |
|---------|-------|---------|
| `QuestionAnswerAdvisor` | before | RAG — inject retrieved docs into prompt |
| `PromptChatMemoryAdvisor` | before | Inject chat history into prompt |
| `SafeGuardAdvisor` | before+after | Block sensitive keywords |
| `MessageChatMemoryAdvisor` | before+after | Store retrieve conversation in messages format |

---

## 5. Chaining Advisors

You can chain multiple advisors. They execute in order (ascending by `getOrder()`).

```java
@Bean
public ChatClient chatClient(ChatClient.Builder builder, VectorStore vectorStore) {
    ChatMemory memory = new InMemoryChatMemory();

    return builder
            .defaultSystem("You are a helpful, secure assistant.")
            .defaultAdvisors(
                    // Order matters: RAG first (adds context), then memory, then guardrail
                    QuestionAnswerAdvisor.builder(vectorStore)
                            .searchRequest(SearchRequest.builder().topK(3).build())
                            .build(),
                    PromptChatMemoryAdvisor.builder(memory)
                            .conversationId("default")
                            .build(),
                    SafeGuardAdvisor.builder()
                            .addProvideKeywords("password", "secret")
                            .build()
            )
            .build();
}
```

---

## 6. Creating a Custom Advisor

### 6.1 Logging Advisor

Log every prompt and response for auditing:

```java
import org.springframework.ai.chat.client.advisor.Advisor;
import org.springframework.ai.chat.client.AdvisedRequest;
import org.springframework.ai.chat.client.AdvisedResponse;

@Component
public class LoggingAdvisor implements Advisor {

    private static final Logger log = LoggerFactory.getLogger(LoggingAdvisor.class);

    @Override
    public String getName() {
        return "LoggingAdvisor";
    }

    @Override
    public int getOrder() {
        return 0;  // run first on request, last on response
    }

    @Override
    public AdvisedRequest before(AdvisedRequest request, AdvisedResponse advisorView) {
        log.info("PROMPT to model: {}", request);
        return request;  // pass through unchanged
    }

    @Override
    public AdvisedResponse after(AdvisedResponse response, AdvisedRequest advisorRequest) {
        log.info("RESPONSE from model: {}", response);
        return response;  // pass through unchanged
    }
}
```

### 6.2 Token Counting Advisor

Track token usage per request:

```java
import java.util.concurrent.atomic.AtomicLong;

@Component
public class TokenCountingAdvisor implements Advisor {

    private final AtomicLong totalPromptTokens = new AtomicLong(0);
    private final AtomicLong totalCompletionTokens = new AtomicLong(0);

    @Override
    public String getName() {
        return "TokenCountingAdvisor";
    }

    @Override
    public int getOrder() {
        return 10;
    }

    @Override
    public AdvisedResponse after(AdvisedResponse response, AdvisedRequest advisorRequest) {
        if (response.response().getMetadata() != null
                && response.response().getMetadata().getUsage() != null) {
            var usage = response.response().getMetadata().getUsage();
            totalPromptTokens.addAndGet(usage.getPromptTokens());
            totalCompletionTokens.addAndGet(usage.getCompletionTokens());
        }
        return response;
    }

    public long getTotalPromptTokens() { return totalPromptTokens.get(); }
    public long getTotalCompletionTokens() { return totalCompletionTokens.get(); }
}
```

### 6.3 Guardrail Advisor (Content Filtering)

Block requests or responses containing sensitive content:

```java
@Component
public class ContentFilterAdvisor implements Advisor {

    private static final List<String> BLOCKED_TOPICS =
            List.of("weapons", "drugs", "illegal activities");

    @Override
    public String getName() { return "ContentFilterAdvisor"; }

    @Override
    public int getOrder() { return 5; }

    @Override
    public AdvisedRequest before(AdvisedRequest request, AdvisedResponse advisorView) {
        String text = request.request().messages().stream()
                .map(m -> m.getText())
                .reduce("", String::concat);

        for (String blocked : BLOCKED_TOPICS) {
            if (text.toLowerCase().contains(blocked)) {
                // Replace request with a refusal message
                return AdvisedRequest.from(request)
                        .build();
            }
        }
        return request;
    }

    @Override
    public AdvisedResponse after(AdvisedResponse response, AdvisedRequest advisorRequest) {
        // Also check the response
        String text = response.response().getResult().getOutput().getText();
        if (BLOCKED_TOPICS.stream().anyMatch(t -> text.toLowerCase().contains(t))) {
            return AdvisedResponse.from(response)
                    .build();
        }
        return response;
    }
}
```

---

## 7. Recursive Advisors

Spring AI 2.0 introduced **recursive advisors** — advisors that can trigger additional model calls. For example, a "self-check" advisor that calls the model a second time to verify the quality of the first response.

### 7.1 Example: Response Self-Critic

```java
@Component
public class SelfCriticAdvisor implements Advisor {

    private final ChatClient.Builder chatClientBuilder;

    public SelfCriticAdvisor(ChatClient.Builder chatClientBuilder) {
        this.chatClientBuilder = chatClientBuilder;
    }

    @Override
    public String getName() { return "SelfCriticAdvisor"; }

    @Override
    public int getOrder() { return 20; }

    @Override
    public AdvisedResponse after(AdvisedResponse response, AdvisedRequest advisorRequest) {
        String originalResponse = response.response().getResult().getOutput().getText();

        // Trigger a second model call to self-critique
        ChatClient critic = chatClientBuilder.build();
        String critique = critic.prompt()
                .system("You are a quality reviewer. " +
                        "Rate the following answer from 1-10 and suggest improvements.")
                .user(originalResponse)
                .call()
                .content();

        // Return the original response (the critique is logged, not returned)
        log.info("Self-critique: {}", critique);
        return response;
    }
}
```

> Recursive advisors allow sophisticated patterns but can increase latency and cost — use carefully in production.

---

## 8. Using Advisors Per-Request vs. Default

### 8.1 As Default (for all prompts)

```java
@Bean
public ChatClient chatClient(ChatClient.Builder builder) {
    return builder
            .defaultAdvisors(loggingAdvisor, ragAdvisor)
            .build();
}
```

### 8.2 Per-Request (for specific prompts)

```java
String answer = chatClient.prompt()
    .user("What is our refund policy?")
    .advisors(ragAdvisor)    // only this prompt gets RAG
    .call()
    .content();

String joke = chatClient.prompt()
    .user("Tell me a joke")
    // no advisor — raw model call
    .call()
    .content();
```

---

## 9. Hands-On Lab

### Lab 10.1: Logging + Metrics Advisor

1. Create a `LoggingAdvisor` that logs all prompts and responses (to stdout and/or a file)
2. Create a `TokenCountingAdvisor` that tracks cumulative token usage
3. Expose a `GET /api/metrics` endpoint to view accumulated token counts and request count
4. Chain both advisors in your `ChatClient`

### Lab 10.2: Custom Guardrail Advisor

1. Implement a `ProfanityFilterAdvisor` that checks both the user input and the model's response for profanity
2. If profanity is detected in the user input, return a standard "I cannot help with that" response
3. If detected in the model's output, replace it with a sanitized version
4. Make the blocklist configurable via `application.yml`

### Lab 10.3: Self-Critic Pipeline

1. Implement a `SelfCriticAdvisor` (recursive) that sends the model's response back for quality evaluation
2. If the quality score is below 6/10, regenerate the answer with additional guidance
3. Compare original vs. regenerated answers for 10 different questions

---

## 10. References

- Advisors API: <https://docs.spring.io/spring-ai/reference/api/advisors.html>
- Recursive Advisors: <https://docs.spring.io/spring-ai/reference/api/advisors-recursive.html>

---

**Next:** [Module 11 — Chat Memory and Conversation State →](11-chat-memory.md)