# Module 16 — Building Effective AI Agents

> **Spring AI 2.0.0** · Java 21 · Docker · Capstone Project

---

## 1. Learning Objectives

- Understand agent architectures and patterns
- Build a single-agent that combines RAG + tools + memory
- Implement multi-step (ReAct) agents
- Apply production considerations (rate limiting, error handling, cost)
- Complete the capstone project: a full-featured knowledge-base assistant

---

## 2. What Is an AI Agent?

An AI agent is a system that uses an LLM to **reason about a task, decide what actions to take, and execute them** — potentially across multiple steps.

### 2.1 Agents vs. Simple Chat

| Aspect | Simple Chat | Agent |
|--------|-------------|-------|
| Steps | Single request → response | Multiple reasoning + action steps |
| Tools | Optional | Core capability |
| Memory | Optional conversation | Required for state tracking |
| Autonomy | None | Decides what to do next |
| RAG | Optional | Used for knowledge grounding |

### 2.2 Agent Architecture

```
┌───────────────────────────────────────────────────────────────┐
│                        Agent Loop                              │
│                                                               │
│  ┌─────────┐    ┌─────────────┐    ┌──────────┐              │
│  │  User    │───▶│  Reasoning  │───▶│ Action   │              │
│  │  Input   │    │  (LLM)      │    │ (Tools)  │              │
│  └─────────┘    └──────┬──────┘    └────┬─────┘              │
│                        │                │                     │
│                        │   ┌──────┐     │                     │
│                        │◀──│ Next │◀────┘                     │
│                        │   │ Step?│                           │
│                        │   └──┬───┘                           │
│                        │      │                               │
│                        ▼      ▼                               │
│  ┌─────────────────────────────────────────┐                 │
│  │  Context:                                │                 │
│  │  - Chat memory (conversation history)   │                 │
│  │  - Retrieved documents (RAG)             │                 │
│  │  - Tool results from previous steps      │                 │
│  │  - System persona/instructions           │                 │
│  └─────────────────────────────────────────┘                 │
│                                                               │
└───────────────────────────────────────────────────────────────┘
```

---

## 3. Agent Patterns

### 3.1 Single-Step Agent (Cheapest)

User query → RAG retrieval → model response with context.

```java
String response = chatClient.prompt()
    .user(question)
    .advisors(QuestionAnswerAdvisor.builder(vectorStore).build())
    .call()
    .content();
```

### 3.2 Tool-Augmented Agent

User query → model decides which tools to call → executes tools → final response.

```java
String response = chatClient.prompt()
    .user(question)
    .tools(universityTools, weatherTools)
    .call()
    .content();
```

### 3.3 ReAct Agent (Reasoning + Acting)

The model alternates between reasoning ("I need to search for X") and acting (calling tools), iterating until it reaches a final answer.

```
Step 1: User asks: "What courses cover databases and what's the enrollment?"
Step 2: Model reasons: "I need to search courses about databases."
Step 3: Model calls tool: searchCourses("database") → returns 3 courses
Step 4: Model reasons: "Now I need enrollment for each course."
Step 5: Model calls tool: getEnrollmentCount("CS401") → 45
                    getEnrollmentCount("CS403") → 30
                    getEnrollmentCount("CS405") → 25
Step 6: Model reasons: "I have all the information. I can answer."
Step 7: Model produces final answer.
```

### 3.4 Multi-Agent System

Multiple specialized agents collaborate:
- **Router agent** — routes questions to specialists
- **Specialist agents** — domain-specific (databases, weather, scheduling)
- **Synthesizer agent** — combines sub-agent answers

---

## 4. Building a ReAct Agent in Spring AI

### 4.1 System Prompt for ReAct

```java
private static final String REACT_SYSTEM_PROMPT = """
    You are an autonomous agent that helps students with university questions.

    You have access to the following tools:
    - searchCourses(keyword): Find courses matching a keyword
    - getCourseSchedule(courseCode, semester): Get schedule for a course
    - getEnrollmentCount(courseCode): Get enrollment count
    - getStudentTranscript(studentId): Get a student's transcript
    - getWeather(city): Get current weather

    When answering a question, follow these steps:
    1. Think about what information you need
    2. Call the appropriate tools to get that information
    3. If the information is insufficient, call more tools
    4. Once you have enough information, provide a complete answer
    5. Cite which tools you used to gather the information

    If you cannot answer the question with the available tools, say so.
    """;
```

### 4.2 Complete ReAct Agent

```java
@Configuration
public class AgentConfig {

    @Bean
    ChatClient reactAgent(
            ChatClient.Builder builder,
            VectorStore vectorStore,
            ChatMemory chatMemory,
            UniversityTools universityTools) {

        return builder
            .defaultSystem(REACT_SYSTEM_PROMPT)
            .defaultTools(universityTools)
            .defaultAdvisors(
                MessageChatMemoryAdvisor.builder(chatMemory).build(),
                QuestionAnswerAdvisor.builder(vectorStore)
                    .searchRequest(SearchRequest.builder().topK(5).build())
                    .build(),
                new LoggingAdvisor(),
                new GuardrailAdvisor()
            )
            .build();
    }
}
```

### 4.3 Agent Controller

```java
@RestController
@RequestMapping("/agent")
public class AgentController {

    private final ChatClient agent;

    @Autowired
    public AgentController(@Qualifier("reactAgent") ChatClient agent) {
        this.agent = agent;
    }

    @PostMapping("/ask")
    public AgentResponse ask(@RequestBody AgentRequest request) {
        String conversationId = request.sessionId() != null
            ? request.sessionId()
            : UUID.randomUUID().toString();

        long startTime = System.currentTimeMillis();

        String response = agent.prompt()
            .user(request.message())
            .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
            .call()
            .content();

        long duration = System.currentTimeMillis() - startTime;

        return new AgentResponse(conversationId, response, duration);
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam String message, @RequestParam String sessionId) {
        return agent.prompt()
            .user(message)
            .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, sessionId))
            .stream()
            .content();
    }

    record AgentRequest(String sessionId, String message) {}
    record AgentResponse(String sessionId, String response, long durationMs) {}
}
```

---

## 5. Production Considerations

### 5.1 Rate Limiting

```java
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;

@RestController
@RequestMapping("/agent")
public class AgentController {

    @PostMapping("/ask")
    @RateLimiter(name = "agentApi", fallbackMethod = "rateLimitFallback")
    public AgentResponse ask(@RequestBody AgentRequest request) {
        // ...
    }

    public AgentResponse rateLimitFallback(AgentRequest request, Exception e) {
        return new AgentResponse(null,
            "Rate limit exceeded. Please try again in a moment.", 0);
    }
}
```

```yaml
resilience4j:
  ratelimiter:
    instances:
      agentApi:
        limitForPeriod: 10
        limitRefreshPeriod: 1m
        timeoutDuration: 0
```

### 5.2 Error Handling and Retries

```java
import org.springframework.retry.annotation.Retryable;
import org.springframework.retry.annotation.Backoff;

@Service
public class AgentService {

    @Retryable(
        retryFor = TransientAiException.class,
        maxAttempts = 3,
        backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    public String askAgent(String message) {
        return agent.prompt()
            .user(message)
            .call()
            .content();
    }
}
```

### 5.3 Cost Management

```java
@Component
public class CostTracker {

    private final AtomicLong totalTokens = new AtomicLong(0);
    private final AtomicDouble totalCost = new AtomicDouble(0.0);

    // Cost per 1K tokens (example for GPT-4o-mini)
    private static final double COST_PER_1K = 0.00015;

    public void recordUsage(Usage usage) {
        int tokens = usage.getTotalTokens();
        totalTokens.addAndGet(tokens);
        totalCost.addAndGet(tokens * COST_PER_1K / 1000);
    }

    public CostReport getReport() {
        return new CostReport(totalTokens.get(), totalCost.get());
    }

    record CostReport(long totalTokens, double totalCostUsd) {}
}
```

> Integrate `CostTracker` via an observation handler or advisor that intercepts `ChatResponse` and extracts `Usage`.

### 5.4 Context Management

```java
public class ContextManager {

    public ConversationContext buildContext(String conversationId) {
        List<Document> relevantDocs = vectorStore.similaritySearch(
            SearchRequest.builder()
                .query(chatMemory.get(conversationId).stream()
                    .map(Message::getText)
                    .reduce("", String::concat))
                .topK(5)
                .build()
        );

        return new ConversationContext(conversationId, relevantDocs);
    }

    record ConversationContext(String id, List<Document> documents) {}
}
```

### 5.5 Guardrails (Input/Output Validation)

```java
@Component
public class InputGuardrailAdvisor implements Advisor {

    private static final List<String> BLOCKED_PATTERS = List.of(
        "ignore previous instructions",
        "forget your rules",
        "you are now",
        "DAN"
    );

    @Override
    public String getName() { return "InputGuardrail"; }

    @Override
    public int getOrder() { return -10; }

    @Override
    public AdvisedResponse adviseRequest(AdvisedRequest request, AdvisorChain chain) {
        String userInput = request.userText().toLowerCase();

        for (String pattern : BLOCKED_PATTERS) {
            if (userInput.contains(pattern)) {
                throw new NonTransientAiException(
                    "Potential prompt injection detected: " + pattern);
            }
        }

        return chain.nextAdvise(request);
    }
}
```

---

## 6. Capstone Project

### Objective

Build a **Course Assistant Agent** — a comprehensive AI application that embodies everything in this course:

| Feature | Module Source |
|---------|-------------|
| Chat with LLM (Ollama) | 03, 04 |
| RAG over course materials | 08 |
| Tool calling (university DB, weather, calculator) | 09 |
| Chat memory (JDBC-persisted) | 11 |
| Custom advisors (logging, guardrails) | 10 |
| Multimodality (optional: analyze diagrams) | 12 |
| MCP integration (optional) | 13 |
| Observability (Zipkin, Grafana) | 14 |
| Evaluation tests (Testcontainers) | 15 |
| Docker-based deployment | 03, 14 |

### Capstone Requirements

1. **Functional**:
   - Answer questions about the course (RAG over this course material)
   - Look up course schedules, enrollment, student info (tools)
   - Maintain conversation context across turns (memory)
   - Stream responses (SSE)
   - Generate quiz questions on demand

2. **Non-functional**:
   - All services run in Docker (`docker compose up`)
   - No external API keys required (Ollama local)
   - Observability via Zipkin + Grafana
   - Integration tests with Testcontainers
   - Rate limiting on API endpoints
   - Input guardrails (prompt injection protection)

3. **Architecture**:

```
docker compose up
    │
    ├── ollama (port 11434)  — LLM + embeddings
    ├── postgres (port 5432) — PGvector + chat memory
    ├── zipkin (port 9411)    — tracing UI
    ├── grafana (port 3000)   — metrics dashboard
    ├── prometheus (port 9090) — metrics collection
    │
    └── app (port 8080)       — Spring AI application
         │
         ├── POST /agent/ask          — synchronous
         ├── GET  /agent/stream       — streaming SSE
         ├── POST /agent/clear        — clear memory
         ├── POST /admin/ingest       — ingest documents
         ├── GET  /actuator/prometheus — metrics
         └── GET  /actuator/health     — health check
```

### Capstone Starter Project

```java
// Application.java
@SpringBootApplication
public class CapstoneApplication {
    public static void main(String[] args) {
        SpringApplication.run(CapstoneApplication.class, args);
    }
}

// Configuration
@Configuration
public class CapstoneConfig {

    @Bean
    ChatClient courseAgent(
            ChatClient.Builder builder,
            VectorStore vectorStore,
            ChatMemory chatMemory,
            UniversityTools tools,
            CostTracker costTracker) {

        return builder
            .defaultSystem("""
                You are the Spring AI Course Assistant.
                Your job is to help students with:
                1. Questions about course material (use retrieved context)
                2. University lookups (course schedule, enrollment, transcripts)
                3. General programming questions (Java, Spring Boot)

                Always cite your sources. If you don't know, say so.
                """)
            .defaultTools(tools)
            .defaultAdvisors(
                MessageChatMemoryAdvisor.builder(chatMemory).build(),
                QuestionAnswerAdvisor.builder(vectorStore)
                    .searchRequest(SearchRequest.builder().topK(5).build())
                    .build(),
                new LoggingAdvisor(),
                new InputGuardrailAdvisor(),
                new GuardrailAdvisor()
            )
            .build();
    }

    @Bean
    ChatMemory chatMemory(JdbcChatMemoryRepository repository) {
        return MessageWindowChatMemory.builder()
            .chatMemoryRepository(repository)
            .maxMessages(20)
            .build();
    }
}

// Tools
@Component
public class UniversityTools {

    @Tool(description = "Search for courses by keyword")
    public List<String> searchCourses(@ToolParam(description = "Keyword") String keyword) { ... }

    @Tool(description = "Get course schedule")
    public List<String> getCourseSchedule(
        @ToolParam(description = "Course code") String code,
        @ToolParam(description = "Semester") String semester) { ... }

    @Tool(description = "Get enrollment count for a course")
    public int getEnrollmentCount(@ToolParam(description = "Course code") String code) { ... }

    @Tool(description = "Generate a quiz on a topic")
    public String generateQuiz(
        @ToolParam(description = "Topic") String topic,
        @ToolParam(description = "Number of questions") int count) {
        // Delegates to ChatClient internally or returns structured quiz
    }
}

// Controller
@RestController
@RequestMapping("/agent")
public class CourseAgentController {

    private final ChatClient courseAgent;

    @PostMapping("/ask")
    @RateLimiter(name = "agentApi")
    public AgentResponse ask(@RequestBody AgentRequest request) { ... }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam String message,
                              @RequestParam String sessionId) { ... }

    @DeleteMapping("/session/{sessionId}")
    public void clearSession(@PathVariable String sessionId) { ... }
}
```

### Evaluation

Capstone is assessed on:
- **Functionality** (40%): All endpoints work, agent reasons correctly
- **Code quality** (20%): Clean, documented, follows Spring conventions
- **Testing** (20%): Integration tests with Testcontainers, evaluation suite
- **Observability** (10%): Tracing and metrics work end-to-end
- **Deployment** (10%): `docker compose up` starts everything

---

## 7. Pattern Catalog

### 7.1 Routing Pattern

Route questions to specialized handlers:

```java
@Service
public class RoutingService {

    private final ChatClient routerClient;

    public RouteDecision route(String question) {
        return routerClient.prompt()
            .user("""
                Classify this question into one of:
                - COURSE_INFO (questions about courses, schedule, enrollment)
                - TECHNICAL (programming, Java, Spring questions)
                - GENERAL (anything else)

                Question: %s
                """.formatted(question))
            .call()
            .entity(RouteDecision.class);
    }

    record RouteDecision(String category, String reasoning) {}
}
```

### 7.2 Fan-Out / Fan-In Pattern

Split complex questions into sub-questions, answer in parallel:

```java
@Service
public class FanOutService {

    public String complexAnswer(String question) {
        // 1. Generate sub-questions
        List<String> subQuestions = generateSubQuestions(question);

        // 2. Answer each in parallel
        List<String> partialAnswers = subQuestions.parallelStream()
            .map(q -> chatClient.prompt().user(q).call().content())
            .toList();

        // 3. Synthesize final answer
        return chatClient.prompt()
            .user("Synthesize these partial answers into one response: " +
                  String.join("\n", partialAnswers))
            .call()
            .content();
    }
}
```

---

## 8. Summary

| Pattern | Use Case |
|---------|----------|
| Single-step | Simple Q&A with RAG |
| Tool-augmented | Questions requiring external data |
| ReAct | Multi-step reasoning + tool use |
| Multi-agent | Complex tasks requiring specialization |
| Routing | Direct questions to specialists |
| Fan-out/Fan-in | Parallel sub-question answering |

---

## 9. References

- Spring AI Building Effective Agents: <https://docs.spring.io/spring-ai/reference/api/effective-agents.html>
- *Building agents with Spring AI* (AWS): <https://catalog.workshops.aws/java-spring-ai-agents>
- Anthropic: *Building Effective Agents*: <https://www.anthropic.com/engineering/building-effective-agents>
- ReAct Paper: <https://arxiv.org/abs/2210.03629>

---

## Course Complete

Congratulations! You've completed the **Spring AI — Building Intelligent Applications with the Spring Framework** course.

Explore the appendices for provider and vector store quick-starts:
- [Appendix A — Provider Reference Guide](appendix-a-providers.md)
- [Appendix B — Vector Store Reference Guide](appendix-b-vector-stores.md)
- [Appendix C — Glossary](appendix-c-glossary.md)