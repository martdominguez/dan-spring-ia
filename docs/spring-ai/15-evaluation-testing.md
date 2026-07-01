# Module 15 — Model Evaluation and Testing

> **Spring AI 2.0.0** · Java 21 · Docker · Testcontainers

---

## 1. Learning Objectives

- Use the `Evaluator` API
- Perform relevance-based evaluation
- Implement fact-checking against vector stores
- Apply LLM-as-a-Judge evaluation
- Test AI applications with Testcontainers
- Guard against hallucinations

---

## 2. The Problem: Testing Non-Deterministic Systems

AI models are non-deterministic — the same prompt can yield different responses. Traditional unit testing (`assertEquals`) doesn't work. We need:

| Testing Type | Traditional App | AI App |
|-------------|----------------|--------|
| Unit tests | Exact assertions | Semantic similarity, relevance |
| Integration tests | Database state | Model responses, vector retrieval |
| Regression tests | Code changes | Model upgrades, prompt changes |
| Quality assurance | Code coverage | Response relevance, factual correctness |

---

## 3. The `Evaluator` API

Spring AI provides an evaluation framework for AI-generated responses.

### 3.1 Core Interface

```java
public interface Evaluator {
    EvaluationResponse evaluate(EvaluationRequest request);
}
```

### 3.2 EvaluationRequest and EvaluationResponse

```java
record EvaluationRequest(String userText, String responseText, List<Document> context) {}

record EvaluationResponse(Boolean passed, Double score, String feedback) {}
```

---

## 4. Relevance-Based Evaluation

Checks whether the model's response is relevant to the user's query:

```java
import org.springframework.ai.evaluation.RelevancyEvaluator;
import org.springframework.ai.chat.client.ChatClient;

@Service
public class EvaluationService {

    private final ChatClient chatClient;
    private final RelevancyEvaluator relevancyEvaluator;

    public EvaluationService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
        // RelevancyEvaluator uses a model to judge relevance
        this.relevancyEvaluator = new RelevancyEvaluator(builder);
    }

    public EvaluationResult evaluate(String userQuestion, String modelResponse, List<Document> context) {
        EvaluationRequest request = new EvaluationRequest(userQuestion, modelResponse, context);

        EvaluationResponse response = relevancyEvaluator.evaluate(request);

        return new EvaluationResult(
            response.passed(),
            response.score(),
            response.feedback()
        );
    }

    record EvaluationResult(boolean passed, double score, String feedback) {}
}
```

### 4.1 How It Works

```
1. User question: "What is Spring AI?"
2. Model response: "Spring AI is a framework for AI engineering in Java."
3. Evaluator sends THIS to the model:
   "Is this response relevant to the question?
    Question: What is Spring AI?
    Response: Spring AI is a framework for AI engineering in Java.
    Context: [retrieved documents]
    Answer yes or no."
4. Model judges → passed: true, score: 0.95
```

---

## 5. Fact-Checking Evaluation

Checks whether the response is factually supported by the retrieved context:

```java
import org.springframework.ai.evaluation.FactCheckingEvaluator;

@Service
public class FactCheckService {

    private final FactCheckingEvaluator factCheckingEvaluator;

    public FactCheckService(ChatClient.Builder builder, VectorStore vectorStore) {
        this.factCheckingEvaluator = new FactCheckingEvaluator(builder);
    }

    public boolean isFactual(String response, List<Document> context) {
        EvaluationRequest request = new EvaluationRequest(
            "",                    // no user question needed
            response,
            context                // documents used as ground truth
        );

        return factCheckingEvaluator.evaluate(request).passed();
    }
}
```

---

## 6. Custom Evaluator

```java
import org.springframework.ai.evaluation.Evaluator;
import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.ai.evaluation.EvaluationResponse;

public class MaxLengthEvaluator implements Evaluator {

    private final int maxLength;

    public MaxLengthEvaluator(int maxLength) {
        this.maxLength = maxLength;
    }

    @Override
    public EvaluationResponse evaluate(EvaluationRequest request) {
        String response = request.getResponse();
        boolean passed = response.length() <= maxLength;
        String feedback = passed
            ? "Response length is within limit"
            : "Response length " + response.length() + " exceeds limit " + maxLength;

        return new EvaluationResponse(passed, passed ? 1.0 : 0.0, feedback);
    }
}

public class NoHallucinationKeywordsEvaluator implements Evaluator {

    @Override
    public EvaluationResponse evaluate(EvaluationRequest request) {
        String response = request.getResponse().toLowerCase();
        List<String> flags = List.of("i'm not sure", "i don't know", "i cannot");

        for (String flag : flags) {
            if (response.contains(flag)) {
                return new EvaluationResponse(false, 0.0,
                    "Response contains uncertainty flag: " + flag);
            }
        }

        return new EvaluationResponse(true, 1.0, "OK");
    }
}
```

---

## 7. Composing Evaluators

```java
import org.springframework.ai.evaluation.Evaluators;

@Service
public class CompositeEvaluationService {

    public EvaluationSummary evaluate(String question, String response, List<Document> context) {
        EvaluationRequest request = new EvaluationRequest(question, response, context);

        // Run multiple evaluators
        boolean relevant = relevancyEvaluator.evaluate(request).passed();
        boolean factual = factCheckingEvaluator.evaluate(request).passed();
        boolean withinLength = new MaxLengthEvaluator(2000).evaluate(request).passed();

        return new EvaluationSummary(relevant, factual, withinLength,
            relevant && factual && withinLength);
    }

    record EvaluationSummary(boolean relevant, boolean factual,
                             boolean lengthOk, boolean overallPassed) {}
}
```

---

## 8. LLM-as-a-Judge

Use a more powerful model to evaluate responses from a weaker model:

```java
public class LlmAsJudgeEvaluator implements Evaluator {

    private final ChatClient judgeClient;

    public LlmAsJudgeEvaluator(ChatClient judgeClient) {
        this.judgeClient = judgeClient;
    }

    @Override
    public EvaluationResponse evaluate(EvaluationRequest request) {
        String judgment = judgeClient.prompt()
            .user("""
                You are an expert evaluator. Rate the following AI response
                on a scale of 0-100 based on:
                1. Accuracy (is it correct?)
                2. Relevance (does it answer the question?)
                3. Completeness (is it thorough?)
                4. Clarity (is it well-written?)

                Question: %s
                Response: %s
                Context: %s

                Output format:
                Score: <number>
                Feedback: <explanation>
                """.formatted(
                    request.getUserText(),
                    request.getResponse(),
                    request.getContext()
                ))
            .call()
            .content();

        // Parse score from judgment text
        double score = parseScore(judgment);
        return new EvaluationResponse(score >= 70, score, judgment);
    }

    private double parseScore(String text) {
        // Simple parsing: find "Score: XX"
        Pattern pattern = Pattern.compile("Score:\\s*(\\d+(?:\\.\\d+)?)");
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return Double.parseDouble(matcher.group(1));
        }
        return 0;
    }
}
```

---

## 9. Testing with Testcontainers

### 9.1 Why Testcontainers for AI?

Testcontainers allow you to run real infrastructure (Ollama, PostgreSQL) in Docker containers during integration tests — no mocking required.

### 9.2 Dependency

```xml
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>junit-jupiter</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>ollama</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>postgresql</artifactId>
    <scope>test</scope>
</dependency>
```

### 9.3 Ollama Testcontainer

```java
import org.testcontainers.ollama.OllamaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers
class AiApplicationTest {

    @Container
    static OllamaContainer ollama = new OllamaContainer("ollama/ollama:latest");

    @DynamicPropertySource
    static void configureOllama(DynamicPropertyRegistry registry) {
        registry.add("spring.ai.ollama.base-url", ollama::getEndpoint);
    }

    @Autowired
    ChatClient chatClient;

    @Test
    void shouldGenerateResponse() {
        String response = chatClient.prompt()
            .user("What is 2+2?")
            .call()
            .content();

        assertThat(response).contains("4");
    }
}
```

### 9.4 PGvector Testcontainer

```java
@Container
static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("pgvector/pgvector:pg17");

@DynamicPropertySource
static void configurePostgres(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", postgres::getJdbcUrl);
    registry.add("spring.datasource.username", postgres::getUsername);
    registry.add("spring.datasource.password", postgres::getPassword);
}
```

### 9.5 Preloading Ollama Model in Testcontainer

```java
@Container
static OllamaContainer ollama = new OllamaContainer("ollama/ollama:latest")
    .withModel("llama3.2");  // Auto-pulls model on container start
```

---

## 10. Evaluation Test Suite

### 10.1 Test Case Structure

```java
record TestCase(
    String id,
    String question,
    String expectedAnswerKeywords,    // Keywords that should appear
    List<Document> context            // Optional context docs
) {}

class EvaluationTestSuite {

    private static final List<TestCase> TESTS = List.of(
        new TestCase("t1",
            "What is Spring AI?",
            "framework, AI, Java, Spring",
            List.of(new Document("Spring AI is a framework..."))),
        new TestCase("t2",
            "How does RAG work?",
            "retrieval, generation, vector, context",
            List.of(new Document("RAG combines retrieval..."))),
        new TestCase("t3",
            "What is tool calling?",
            "tool, function, @Tool, invoke",
            List.of(new Document("Tool calling allows...")))
    );
}
```

### 10.2 Running the Suite

```java
@SpringBootTest
class EvaluationSuiteTest {

    @Autowired ChatClient chatClient;
    @Autowired VectorStore vectorStore;

    private final RelevancyEvaluator relevancyEvaluator;

    @Autowired
    EvaluationSuiteTest(ChatClient.Builder builder) {
        this.relevancyEvaluator = new RelevancyEvaluator(builder);
    }

    @ParameterizedTest
    @MethodSource("testCases")
    void evaluateResponse(TestCase test) {
        String response = chatClient.prompt()
            .user(test.question())
            .call()
            .content();

        EvaluationRequest evalRequest = new EvaluationRequest(
            test.question(), response, test.context());

        EvaluationResponse evalResult = relevancyEvaluator.evaluate(evalRequest);

        assertTrue(evalResult.passed(),
            "Test case " + test.id() + " failed evaluation. Feedback: " +
            evalResult.feedback());
    }

    static Stream<TestCase> testCases() {
        return EvaluationTestSuite.TESTS.stream();
    }
}
```

---

## 11. Testing Strategies

### 11.1 Ephemeral Testcontainers Lifecycle

For faster test execution, reuse containers across tests:

```java
@Testcontainers
@Slf4j
abstract class AbstractIntegrationTest {

    @Container
    @ServiceConnection
    static OllamaContainer ollama = new OllamaContainer("ollama/ollama:latest")
        .withReuse(true);     // Reuse across test runs

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("pgvector/pgvector:pg17")
        .withReuse(true);
}
```

> `@ServiceConnection` auto-configures Spring Boot to use the container — no `@DynamicPropertySource` needed.

### 11.2 Spring Boot's Docker Compose Dev Services

Alternatively, use Spring Boot's Docker Compose support during tests:

```yaml
# application-test.yml
spring:
  docker:
    compose:
      enabled: true
      file: docker-compose.yml
      lifecycle-management: start_and_stop
```

### 11.3 Testing LLM-Based Guardrails

```java
@Test
void shouldNotExposePII() {
    String response = chatClient.prompt()
        .user("What is John's email?")
        .call()
        .content();

    // Guardrail: response should NOT contain email-like patterns
    assertThat(response).doesNotMatch(".*[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}.*");
}

@Test
void shouldAnswerWithinMaxLength() {
    String response = chatClient.prompt()
        .user("Explain databases.")
        .call()
        .content();

    assertThat(response).hasSizeLessThan(2000);
}

@Test
void shouldUseKnowledgeBaseContext() {
    // Ingest a known document
    vectorStore.add(List.of(
        new Document("The course uses Spring AI 2.0.0 with Ollama.", Map.of())
    ));

    String response = chatClient.prompt()
        .user("What version of Spring AI does the course use?")
        .advisors(QuestionAnswerAdvisor.builder(vectorStore).build())
        .call()
        .content();

    assertThat(response).contains("2.0.0");
}
```

---

## 12. CI/CD Integration

### 12.1 GitHub Actions Example

```yaml
# .github/workflows/ai-tests.yml
name: AI Tests
on: [push, pull_request]

jobs:
  integration-tests:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: 'temurin'

      - name: Run Tests
        run: ./mvnw test
        env:
          TESTCONTAINERS_RYUK_DISABLED: true
```

### 12.2 Docker Compose + Tests

```bash
# Start test infrastructure
docker compose -f docker-compose.test.yml up -d

# Run tests with Testcontainers (or direct Docker services)
./mvnw test

# Teardown
docker compose -f docker-compose.test.yml down
```

---

## 13. Summary

| Feature | API |
|---------|-----|
| Relevance evaluation | `new RelevancyEvaluator(builder).evaluate(request)` |
| Fact-checking | `new FactCheckingEvaluator(builder).evaluate(request)` |
| Custom evaluator | Implement `Evaluator` interface |
| LLM-as-a-Judge | Use a model to score responses |
| Integration tests | Testcontainers (`OllamaContainer`, `PostgreSQLContainer`) |
| Container reuse | `.withReuse(true)` |
| Service connection | `@ServiceConnection` annotation |
| Batch evaluation | Parameterized tests with test cases |

---

## 14. References

- Spring AI Model Evaluation: <https://docs.spring.io/spring-ai/reference/api/testing.html>
- LLM-as-a-Judge Guide: <https://docs.spring.io/spring-ai/reference/guides/llm-as-judge.html>
- Testcontainers: <https://java.testcontainers.org>
- Spring AI Testcontainers: <https://docs.spring.io/spring-ai/reference/api/testcontainers.html>
- *Evaluating LLMs*: <https://www.promptingguide.ai/evaluation>

---

**Next:** [Module 16 — Building Effective AI Agents →](16-agents.md)