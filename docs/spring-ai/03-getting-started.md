# Module 03 — Getting Started: Your First Spring AI Application

> **Spring AI 2.0.0** · Java 21 · Docker · Maven

---

## 1. Learning Objectives

By the end of this module, you will:
- Bootstrap a Spring AI project using Spring Initializr
- Configure the shared Docker Compose infrastructure
- Run a local LLM with Ollama inside Docker
- Write your first `ChatClient` interaction
- Understand Spring AI's auto-configuration

---

## 2. Project Bootstrap

### 2.1 Using Spring Initializr

Go to [start.spring.io](https://start.spring.io/) and configure:

| Option | Value |
|--------|-------|
| Project | Maven |
| Language | Java |
| Spring Boot | 3.4.x |
| Group | `edu.university` |
| Artifact | `spring-ai-demo` |
| Name | `spring-ai-demo` |
| Package name | `edu.university.springai` |
| Java | 21 |
| Dependencies | **Spring Web**, **Spring AI OpenAI** *or* **Spring AI Ollama** |

> We use **Ollama** as the default provider so all labs run locally without API keys.

Alternatively, generate the project via URL:

```
https://start.spring.io/#!type=maven-project&language=java&platformVersion=3.4.0&packaging=jar&jvmVersion=21&groupId=edu.university&artifactId=spring-ai-demo&name=spring-ai-demo&description=Spring%20AI%20course%20demo&packageName=edu.university.springai&dependencies=web,spring-ai-ollama
```

### 2.2 Manual `pom.xml`

If you prefer manual setup, here is the complete POM:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.4.0</version>
        <relativePath/>
    </parent>

    <groupId>edu.university</groupId>
    <artifactId>spring-ai-demo</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>spring-ai-demo</name>

    <properties>
        <java.version>21</java.version>
        <spring-ai.version>2.0.0</spring-ai.version>
    </properties>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.ai</groupId>
                <artifactId>spring-ai-bom</artifactId>
                <version>${spring-ai.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <dependencies>
        <!-- Spring Boot Web -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <!-- Spring AI — Ollama (local LLM + embeddings, runs in Docker) -->
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-starter-model-ollama</artifactId>
        </dependency>

        <!-- (Optional) Spring AI — OpenAI -->
        <!--
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-starter-model-openai</artifactId>
        </dependency>
        -->

        <!-- Test -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

---

## 3. Docker Compose: Shared Infrastructure

This is the **base `docker-compose.yml`** used throughout the course. It is extended in later modules.

```yaml
# docker-compose.yml
services:
  # ─── Local LLM Server ───
  ollama:
    image: ollama/ollama:latest
    container_name: ollama
    ports:
      - "11434:11434"
    volumes:
      - ollama_data:/root/.ollama
    healthcheck:
      test: ["CMD", "ollama", "list"]
      interval: 10s
      timeout: 5s
      retries: 5

  # ─── PostgreSQL + PGvector ───
  postgres:
    image: pgvector/pgvector:pg17
    container_name: postgres
    environment:
      POSTGRES_USER: springai
      POSTGRES_PASSWORD: springai
      POSTGRES_DB: springai
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U springai"]
      interval: 10s
      timeout: 5s
      retries: 5

  # ─── Redis (vector store + chat memory alternative) ───
  redis:
    image: redis/redis-stack:latest
    container_name: redis
    ports:
      - "6379:6379"
      - "8001:8001"  # RedisInsight UI
    volumes:
      - redis_data:/data

  # ─── Zipkin (distributed tracing UI) ───
  zipkin:
    image: openzipkin/zipkin:latest
    container_name: zipkin
    ports:
      - "9411:9411"

volumes:
  ollama_data:
  postgres_data:
  redis_data:
```

### 3.1 Starting the Infrastructure

```bash
# Start all services
docker compose up -d

# Check status
docker compose ps

# Pull Ollama models (only needed once)
docker exec -it ollama ollama pull llama3.2
docker exec -it ollama ollama pull nomic-embed-text

# Verify Ollama is serving
curl http://localhost:11434/api/tags
```

### 3.2 Service Ports Reference

| Service | URL | Credentials |
|---------|-----|-------------|
| Ollama API | `http://localhost:11434` | — |
| PostgreSQL | `localhost:5432` | `springai` / `springai` |
| Redis | `localhost:6379` | — |
| RedisInsight UI | `http://localhost:8001` | — |
| Zipkin UI | `http://localhost:9411` | — |

---

## 4. Application Configuration

Create `src/main/resources/application.yml`:

### 4.1 Ollama (Default — Local)

```yaml
spring:
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        model: llama3.2
        options:
          temperature: 0.7
      embedding:
        model: nomic-embed-text
```

### 4.2 OpenAI (Alternative — Cloud)

```yaml
spring:
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
      chat:
        options:
          model: gpt-4o-mini
          temperature: 0.7
```

> Store your API key in an environment variable, **never** in source code:
> ```bash
> export OPENAI_API_KEY="sk-..."
> ```

---

## 5. Your First Spring AI Application

### 5.1 The Main Class

```java
package edu.university.springai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

### 5.2 Hello World with `CommandLineRunner`

```java
package edu.university.springai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HelloWorldConfig {

    @Bean
    public CommandLineRunner runner(ChatClient.Builder chatClientBuilder) {
        return args -> {
            ChatClient chatClient = chatClientBuilder.build();

            String response = chatClient.prompt("Tell me a programming joke")
                    .call()
                    .content();

            System.out.println("═══════════════════════════════════════");
            System.out.println("AI Response:");
            System.out.println("═══════════════════════════════════════");
            System.out.println(response);
        };
    }
}
```

### 5.3 Run the Application

```bash
# Ensure Docker services are running
docker compose up -d

# Run with Maven
./mvnw spring-boot:run
```

Expected output:

```
═══════════════════════════════════════
AI Response:
═══════════════════════════════════════
Why do programmers prefer dark mode?
Because light attracts bugs!
```

> The first request may take a few seconds longer while Ollama loads the model into memory. Subsequent requests are faster.

### 5.4 Exposing a REST Endpoint

For a more practical setup, expose the chat via a REST controller:

```java
package edu.university.springai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatClient chatClient;

    public ChatController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @GetMapping
    public String chat(@RequestParam(defaultValue = "Hello!") String message) {
        return chatClient.prompt(message).call().content();
    }

    @PostMapping
    public String chatPost(@RequestBody ChatRequest request) {
        return chatClient.prompt(request.message()).call().content();
    }

    public record ChatRequest(String message) {}
}
```

Test it:

```bash
curl "http://localhost:8080/api/chat?message=What%20is%20Spring%20AI?"

curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"Explain RAG in one sentence"}'
```

---

## 6. How Auto-Configuration Works

Spring AI uses Spring Boot auto-configuration. When the `spring-ai-starter-model-ollama` dependency is on the classpath:

```
spring-ai-starter-model-ollama
    │
    ▼
OllamaAutoConfiguration
    │
    ├── Creates OllamaChatModel bean (implements ChatModel)
    ├── Creates OllamaEmbeddingModel bean (implements EmbeddingModel)
    └── Creates ChatClient.Builder bean (configures ChatClient with defaults)
    │
    ▼
Your @Autowired / constructor-injected ChatClient.Builder
```

The `ChatClient.Builder` bean is auto-configured with your `application.yml` settings. You inject it and call `.build()` to get a `ChatClient` instance.

### Key Auto-Configuration Classes

| Starter | Auto-Configuration Class | Beans Created |
|---------|-------------------------|---------------|
| `spring-ai-starter-model-ollama` | `OllamaAutoConfiguration` | `OllamaChatModel`, `OllamaEmbeddingModel`, `ChatClient.Builder` |
| `spring-ai-starter-model-openai` | `OpenAiAutoConfiguration` | `OpenAiChatModel`, `OpenAiEmbeddingModel`, `ChatClient.Builder` |
| `spring-ai-starter-vector-store-pgvector` | `PgVectorStoreAutoConfiguration` | `VectorStore` |

---

## 7. Project Structure So Far

```
spring-ai-demo/
├── docker-compose.yml
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/edu/university/springai/
│   │   │   ├── Application.java
│   │   │   ├── ChatController.java
│   │   │   └── HelloWorldConfig.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       └── java/edu/university/springai/
│           └── ApplicationTests.java
└── mvnw, mvnw.cmd
```

---

## 8. Common Pitfalls

| Pitfall | Cause | Fix |
|---------|-------|-----|
| `Connection refused: localhost:11434` | Ollama container not running | `docker compose up -d` |
| Long timeout on first request | Model not pulled yet | `docker exec -it ollama ollama pull llama3.2` |
| `NoSuchBeanDefinitionException: ChatClient.Builder` | Spring AI starter not in POM | Add `spring-ai-starter-model-ollama` dependency |
| `model not found` error | Wrong model name in `application.yml` | Verify with `docker exec -it ollama ollama list` |

---

## 9. Hands-On Lab

### Lab 03.1: Build a "Joke Generator" API

**Objective:** Create a REST API that generates jokes by category using Ollama.

1. Start the Docker infrastructure
2. Bootstrap a Spring Boot project with the Ollama starter
3. Create a `JokeController` with an endpoint `GET /api/jokes?category={category}` that uses `ChatClient` to generate a joke
4. Add a `GET /api/jokes/stream?category={category}` endpoint that streams the response using `.stream()`
5. Test both endpoints with `curl`

### Lab 03.2: Switch Providers

**Objective:** Demonstrate provider portability.

1. Add the OpenAI starter to your POM alongside Ollama
2. Set an OpenAI API key via environment variable
3. In `application.yml`, configure OpenAI as the primary provider and Ollama as secondary
4. Create two separate `ChatClient` beans — one for each provider
5. Add an endpoint `GET /api/chat/compare?message={message}` that queries both and returns both responses side by side

---

## 10. References

- Spring AI Getting Started: <https://docs.spring.io/spring-ai/reference/getting-started.html>
- Spring Initializr: <https://start.spring.io/>
- Ollama Documentation: <https://github.com/ollama/ollama>
- PGvector Docker Image: <https://hub.docker.com/r/pgvector/pgvector>
- Spring Boot Reference: <https://docs.spring.io/spring-boot/>

---

**Next:** [Module 04 — Chat Models and the ChatClient API →](04-chat-models-chatclient.md)