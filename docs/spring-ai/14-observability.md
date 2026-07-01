# Module 14 — Observability

> **Spring AI 2.0.0** · Java 21 · Docker

---

## 1. Learning Objectives

- Understand Spring AI's observability model
- Use Micrometer for tracing and metrics on AI operations
- Visualize traces in Zipkin
- Collect metrics with Prometheus and Grafana
- Create custom observation conventions

---

## 2. Why Observability for AI?

AI applications have unique observability challenges:

| Challenge | Why It Matters |
|-----------|----------------|
| **Latency** | Model calls can take 1–30+ seconds; need to identify slow operations |
| **Cost** | Token usage directly impacts cost; must track and alert on usage |
| **Quality** | Model responses are non-deterministic; need to log prompts and responses |
| **Tool calls** | Tool invocations involve external APIs; need tracing across the chain |
| **RAG retrieval** | Did we retrieve relevant docs? How many chunks? What similarity? |

Spring AI integrates with **Micrometer Observation** — the same observability stack used by Spring Boot for HTTP, database, and messaging operations.

---

## 3. Architecture

```
┌─────────────────────────────────────┐
│      Your Spring AI Application      │
│                                     │
│  ChatClient → [Advisor Chain] →     │
│     ChatModel → [Tool Calls]        │
│     EmbeddingModel → VectorStore    │
│         │                           │
│         ▼                           │
│  ┌──────────────────────────────┐  │
│  │  Micrometer Observation API  │  │
│  │  (spans + metrics)           │  │
│  └──────────┬───────────────────┘  │
└─────────────┼───────────────────────┘
              │
    ┌─────────┴─────────┐
    ▼                    ▼
┌────────┐     ┌──────────────┐
│ Zipkin  │     │ Prometheus   │
│ (traces)│     │ (metrics)    │
└────────┘     └──────┬───────┘
                      │
                      ▼
               ┌──────────┐
               │ Grafana  │
               │ (dashboards)│
               └──────────┘
```

---

## 4. Docker Compose — Observability Stack

Extend the shared `docker-compose.yml`:

```yaml
services:
  # ... ollama, postgres, redis from previous modules ...

  zipkin:
    image: openzipkin/zipkin:latest
    container_name: zipkin
    ports:
      - "9411:9411"

  prometheus:
    image: prom/prometheus:latest
    container_name: prometheus
    ports:
      - "9090:9090"
    volumes:
      - ./prometheus.yml:/etc/prometheus/prometheus.yml

  grafana:
    image: grafana/grafana:latest
    container_name: grafana
    ports:
      - "3000:3000"
    environment:
      GF_SECURITY_ADMIN_PASSWORD: admin
    volumes:
      - grafana_data:/var/lib/grafana

volumes:
  grafana_data:
```

`prometheus.yml`:

```yaml
scrape_configs:
  - job_name: 'spring-ai-app'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['host.docker.internal:8080']
```

---

## 5. Dependencies

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-tracing-bridge-brave</artifactId>
</dependency>
<dependency>
    <groupId>io.zipkin.reporter2</groupId>
    <artifactId>zipkin-reporter-brave</artifactId>
</dependency>
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

---

## 6. Configuration

```yaml
spring:
  application:
    name: spring-ai-demo
management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus,metrics
  tracing:
    sampling:
      probability: 1.0    # sample 100% of traces (reduce in production)
  zipkin:
    tracing:
      endpoint: http://localhost:9411/api/v2/spans
  metrics:
    tags:
      application: ${spring.application.name}
```

> `sampling.probability: 1.0` logs every trace in development. In production, use 0.1 (10%) for high-traffic apps.

---

## 7. What Spring AI Observes

Spring AI automatically instruments these operations:

| Instrumentation | Span Name | Metrics |
|-----------------|-----------|---------|
| `ChatClient` | `spring.ai.chat.client` | `spring.ai.chat.client.duration`, token usage |
| `ChatModel` | `spring.ai.chat.model` | `spring.ai.chat.model.duration`, token usage |
| `EmbeddingModel` | `spring.ai.embedding` | `spring.ai.embedding.duration` |
| `VectorStore` | `spring.ai.vectorstore` | `spring.ai.vectorstore.duration` |
| `ToolCallback` | `spring.ai.tool.call` | `spring.ai.tool.call.duration` |
| `Advisor` | `spring.ai.advisor` | `spring.ai.advisor.duration` |

### 7.1 Tracing Tags

Span tags for a `ChatClient` call include:

| Tag | Example | Description |
|-----|---------|-------------|
| `spring.ai.chat.model` | `llama3.2` | Model used |
| `spring.ai.chat.provider` | `ollama` | Provider |
| `spring.ai.chat.options.temperature` | `0.7` | Temperature |
| `spring.ai.chat.usage.prompt_tokens` | `25` | Input tokens |
| `spring.ai.chat.usage.completion_tokens` | `80` | Output tokens |
| `spring.ai.chat.usage.total_tokens` | `105` | Total tokens |

### 7.2 Metrics

Available for Prometheus scraping:

```
spring_ai_chat_client_duration_seconds_count
spring_ai_chat_client_duration_seconds_sum
spring_ai_chat_usage_prompt_tokens_total
spring_ai_chat_usage_completion_tokens_total
spring_ai_vectorstore_duration_seconds_count
spring_ai_tool_call_duration_seconds_count
```

---

## 8. Viewing Traces in Zipkin

1. Start the observability stack: `docker compose up -d zipkin prometheus grafana`
2. Make a few chat requests to your app
3. Open Zipkin UI: <http://localhost:9411>
4. Click "Run Query" to see traces
5. Inspect a trace — you'll see the full chain:

```
Spring AI ChatClient Call
├── QuestionAnswerAdvisor (RAG)
│   ├── VectorStore similarity search
│   └── EmbeddingModel embed query
├── PromptChatMemoryAdvisor
│   └── ChatMemoryRepository JDBC lookup
└── ChatModel (Ollama)
    └── (model inference latency)
```

Each span shows duration, tags, and the timing breakdown.

---

## 9. Grafana Dashboards

1. Open Grafana: <http://localhost:3000> (admin / admin)
2. Add a Prometheus data source: `http://prometheus:9090`
3. Create dashboards with queries:

```promql
# Average chat latency
rate(spring_ai_chat_client_duration_seconds_sum[5m]) / rate(spring_ai_chat_client_duration_seconds_count[5m])

# Token usage over time
rate(spring_ai_chat_usage_total_tokens_total[5m])

# Error rate
rate(spring_ai_chat_client_duration_seconds_count{exception!=""}[5m]) /
  rate(spring_ai_chat_client_duration_seconds_count[5m])
```

---

## 10. Custom Observation

You can create custom observations for application-specific logic:

```java
import io.micrometer.observation.annotation.Observed;

@Service
public class RagPipelineService {

    @Observed(name = "rag.pipeline",
              contextualName = "rag-pipeline-operation",
              lowCardinalityKeyValue = {"operation", "full_rag"})
    public String runRagPipeline(String question) {
        // This entire method will be traced as "rag.pipeline"
        // Any Spring AI calls inside will be nested spans
        return chatClient.prompt()
                .user(question)
                .advisors(ragAdvisor)
                .call()
                .content();
    }
}
```

---

## 11. Programmatic Observation API

For finer control:

```java
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;

@Service
public class CustomObservationService {

    private final ObservationRegistry registry;

    public CustomObservationService(ObservationRegistry registry) {
        this.registry = registry;
    }

    public String withCustomSpan(String name, Supplier<String> operation) {
        return Observation.createNotStarted(name, registry)
                .lowCardinalityKeyValue("service", "ai")
                .start()
                .observe(operation);
    }
}
```

---

## 12. Hands-On Lab

### Lab 14.1: Instrument Your RAG App

1. Add observability dependencies to your Module 08 RAG application
2. Add Zipkin, Prometheus, and Grafana to Docker Compose
3. Make 10 requests to `/api/rag/ask`
4. Open Zipkin and inspect the trace chain — identify which span takes the longest
5. Create a Grafana dashboard showing:
   - Request latency over time
   - Token usage over time
   - Total request count

### Lab 14.2: Custom Metrics

1. Use `MeterRegistry` to create a custom counter for RAG cache hits/misses
2. Create a gauge for active conversations in memory
3. Add a timer for external API tool calls
4. Expose these on `/actuator/prometheus`
5. Visualize in Grafana

---

## 13. References

- Spring AI Observability: <https://docs.spring.io/spring-ai/reference/observability/index.html>
- Micrometer Observation: <https://micrometer.io/docs/observation>
- Zipkin: <https://zipkin.io/>
- Prometheus: <https://prometheus.io/>
- Grafana: <https://grafana.com/>

---

**Next:** [Module 15 — Model Evaluation and Testing →](15-evaluation-testing.md)