# Module 01 — Introduction to Generative AI & the Spring AI Project

> **Spring AI 2.0.0** · Java 21 · Docker

---

## 1. What Is Generative AI?

**Generative AI** refers to a class of artificial intelligence systems capable of generating new content — text, images, audio, code, or other media — in response to user prompts. Unlike traditional ML systems that classify or predict from fixed labels, generative models produce novel outputs that reflect patterns learned from vast training datasets.

### 1.1 The Rise of Large Language Models (LLMs)

At the heart of the current generative AI wave are **Large Language Models (LLMs)** — neural networks trained on enormous text corpora to predict the next token in a sequence. The transformer architecture (Vaswani et al., 2017) enabled training at unprecedented scale, leading to models like GPT, Claude, Llama, and Mistral.

Key properties of modern LLMs:

| Property | Description |
|----------|-------------|
| **Pre-trained** | Trained on massive corpora before deployment; the "P" in GPT |
| **General-purpose** | Can perform diverse tasks without task-specific training |
| **Instruction-tuned** | Fine-tuned to follow human instructions (RLHF, DPO) |
| **Context-aware** | Process input within a context window (e.g., 4K–1M tokens) |
| **Probabilistic** | Generate outputs token by token, non-deterministically |

### 1.2 Beyond Text: The Multimodal Frontier

Generative AI has expanded far beyond text:

| Modality | Input | Output | Example Models |
|----------|-------|--------|----------------|
| Text → Text | Text prompt | Text response | GPT-4, Claude, Llama 3 |
| Text → Image | Text prompt | Image | DALL·E 3, Stable Diffusion |
| Image → Text | Image + prompt | Text description | GPT-4 Vision, Claude Vision |
| Audio → Text | Audio file | Text transcription | Whisper |
| Text → Audio | Text prompt | Audio speech | TTS models, ElevenLabs |

Spring AI provides abstractions for **all of these modalities**.

---

## 2. The AI Integration Challenge

> At its core, Spring AI addresses the fundamental challenge of AI integration: **connecting your enterprise Data and APIs with AI Models.**

An LLM in isolation is powerful but limited:

- **No access to your private data** — an LLM's training data has a cutoff date and does not include your proprietary documents.
- **No access to real-time information** — the model cannot query live APIs, databases, or external systems.
- **No memory of past interactions** — by default, each API call is stateless.
- **No ability to take actions** — the model can generate text but cannot execute code, send emails, or update records.

Spring AI provides the abstractions to solve all four limitations:

```
┌──────────────────────────────────────────────────────────┐
│                     Your Application                      │
│                                                          │
│   ┌──────────┐   ┌──────────┐   ┌──────────┐           │
│   │ ChatClient│   │ VectorStore│   │  Tools   │           │
│   │   API    │   │  (RAG)   │   │ (Function │           │
│   │          │   │          │   │  Calling) │           │
│   └────┬─────┘   └────┬─────┘   └────┬─────┘           │
│        │              │              │                    │
│        │   ┌──────────┴──────────────┘                    │
│        │   │                                              │
│   ┌────┴───┴───┐   ┌──────────────┐                      │
│   │ Chat Memory │   │  Advisors    │                      │
│   │ (State)    │   │ (Patterns)   │                      │
│   └────────────┘   └──────────────┘                      │
│                                                          │
│   ┌──────────────────────────────────────────────────┐   │
│   │            Spring Boot Auto-Configuration        │   │
│   └──────────────────────────────────────────────────┘   │
└──────────────────────────────────────────────────────────┘
        │                                    │
        ▼                                    ▼
   ┌──────────┐                    ┌──────────────────┐
   │ AI Model  │                    │  Vector Database │
   │ Provider  │                    │   Provider       │
   │(OpenAI,   │                    │ (PGvector, Redis,│
   │ Ollama,   │                    │  Chroma, etc.)  │
   │ Claude…)  │                    └──────────────────┘
   └──────────┘
```

---

## 3. What Is Spring AI?

**Spring AI** is an application framework for AI engineering in the Java ecosystem. Its goal is to apply Spring ecosystem design principles — **portability**, **modular design**, and **POJOs as building blocks** — to the AI domain.

### 3.1 Design Principles

| Principle | In Practice |
|-----------|-------------|
| **Portability** | A portable API across AI providers means you can switch from OpenAI to Ollama to Anthropic with minimal code changes |
| **Modular Design** | Each feature (chat, embeddings, vector stores, tools) is an independent module with its own Spring Boot starter |
| **POJOs** | Structured output maps AI responses to plain Java objects (records, POJOs); tool callbacks are simple Java methods |
| **Convention over Configuration** | Spring Boot auto-configuration handles boilerplate; you override only what you need |
| **Testability** | Built-in evaluation APIs and Testcontainers support for integration testing |

### 3.2 Feature Overview

Spring AI 2.0.0 provides:

- **Chat Client API** — fluent API for communicating with AI chat models (similar to `RestClient` / `WebClient`)
- **Model Support** — chat, embedding, image, audio (transcription + TTS), and moderation models
- **Provider Portability** — OpenAI, Anthropic, Google, Amazon Bedrock, Ollama, Mistral, Azure OpenAI, and more
- **Structured Outputs** — map AI model output to POJOs / records
- **Vector Databases** — PGvector, Redis, Chroma, Milvus, Pinecone, Weaviate, Neo4j, and 15+ more
- **Tool Calling** — let the model invoke your Java methods as tools
- **Advisors API** — encapsulate recurring GenAI patterns (RAG, guardrails, memory)
- **Chat Memory** — in-memory, JDBC, Cassandra repositories
- **MCP** — Model Context Protocol client and server support
- **Observability** — Micrometer tracing and metrics
- **ETL Pipeline** — Extract, Transform, Load for document ingestion
- **Model Evaluation** — utilities to evaluate generated content

---

## 4. Spring AI vs. Python Ecosystems

Spring AI draws inspiration from Python projects like **LangChain** and **LlamaIndex** but is **not a direct port**. It reimagines these concepts idiomatically for the Java/Spring ecosystem.

| Aspect | Python (LangChain) | Java (Spring AI) |
|--------|--------------------|--------------------|
| Language | Python | Java 21 |
| Framework | Independent | Spring Boot |
| DI / Config | Manual or custom | Spring IoC + auto-configuration |
| API style | Chain objects | Fluent `ChatClient` (like `RestClient`) |
| Type safety | Dynamic typing | Strong typing, records, generics |
| Enterprise integration | Via plugins | Native Spring ecosystem (Security, Data, Cloud) |
| Deployment | Python servers (uvicorn, gunicorn) | JVM servers (Tomcat, Netty), GraalVM native |
| Observability | Third-party (LangSmith) | Micrometer, OpenTelemetry (native) |
| Vector stores | ~50+ integrations | ~20+ integrations (growing) |

### Why Spring AI for Java Developers?

1. **Leverage existing Spring knowledge** — if you know Spring Boot, you know 80% of Spring AI.
2. **Production-grade infrastructure** — security, observability, data access, and cloud native features are built in.
3. **Enterprise deployment** — JVM performance, GraalVM native images, and Kubernetes readiness.
4. **Type safety** — structured output to records, typed tool callbacks, compile-time checking.
5. **Ecosystem integration** — Spring Security for auth, Spring Data for persistence, Spring Cloud for distribution.

---

## 5. The Spring AI Architecture

```
                    ┌─────────────────────────────────────────┐
                    │            Application Layer             │
                    │  ┌─────────┐  ┌──────────┐  ┌────────┐ │
                    │  │ChatClient│  │ Advisors │  │ Memory │ │
                    │  └────┬────┘  └────┬─────┘  └───┬────┘ │
                    │       │            │             │      │
                    │  ┌────┴────────────┴─────────────┴───┐  │
                    │  │         Tool Calling              │  │
                    │  └───────────────────────────────────┘  │
                    └───────────────────┬─────────────────────┘
                                        │
                    ┌───────────────────┴─────────────────────┐
                    │          Abstraction Layer               │
                    │  ┌──────────┐  ┌──────────┐            │
                    │  │ChatModel │  │EmbeddingModel│           │
                    │  │Interface │  │  Interface │           │
                    │  └────┬─────┘  └─────┬─────┘            │
                    │       │              │                   │
                    │  ┌────┴─────┐  ┌─────┴─────┐            │
                    │  │VectorStore│  │ETL Pipeline│            │
                    │  │Interface │  │  Interface│            │
                    │  └──────────┘  └───────────┘            │
                    └───────────────────┬─────────────────────┘
                                        │
                    ┌───────────────────┴─────────────────────┐
                    │          Implementation Layer            │
                    │                                         │
                    │  Chat:    OpenAI │ Ollama │ Anthropic   │
                    │  Embed:   OpenAI │ Ollama │ Azure      │
                    │  Vector:  PGvector│Redis │ Chroma │ ... │
                    │  Image:   OpenAI │ Stability │ Azure    │
                    │  Audio:   OpenAI │ ElevenLabs           │
                    └─────────────────────────────────────────┘
```

### Key Abstractions

| Abstraction | Interface | Purpose |
|-------------|-----------|---------|
| `ChatModel` | `org.springframework.ai.chat.model.ChatModel` | Send prompts and receive chat completions |
| `EmbeddingModel` | `org.springframework.ai.embedding.model.EmbeddingModel` | Generate vector embeddings from text |
| `VectorStore` | `org.springframework.ai.vectorstore.VectorStore` | Store and search vectors with metadata |
| `ChatClient` | `org.springframework.ai.chat.client.ChatClient` | Fluent API over `ChatModel` (primary entry point) |
| `ToolCallback` | `org.springframework.ai.tool.ToolCallback` | Define tools/functions callable by the model |

---

## 6. Spring Boot Starters

Spring AI follows the Spring Boot starter pattern. Each model provider and vector store has its own starter:

### Model Starters

```xml
<!-- OpenAI -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>

<!-- Ollama (local, Docker) -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-ollama</artifactId>
</dependency>

<!-- Anthropic -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-anthropic</artifactId>
</dependency>
```

### Vector Store Starters

```xml
<!-- PGvector -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-pgvector</artifactId>
</dependency>

<!-- Redis -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-redis</artifactId>
</dependency>
```

> A full list of starters is in [Appendix A](appendix-a-providers.md).

---

## 7. The BOM (Bill of Materials)

Spring AI provides a BOM to ensure consistent versions across modules:

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-bom</artifactId>
            <version>2.0.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

---

## 8. Spring AI Version History

| Version | Release | Key Milestones |
|---------|---------|----------------|
| 0.7.x | Early 2024 | Initial milestones, basic chat + embeddings |
| 1.0.x | 2025 | First stable release, function calling, vector stores |
| 1.1.x | 2025 | MCP support, improved advisors |
| **2.0.0** | **2025/2026** | **Current stable**: redesigned tool calling (`@Tool`), recursive advisors, structured output improvements |

---

## 9. Discussion Questions

1. Why is provider portability important for enterprise AI applications? What are the trade-offs?
2. Compare the Spring AI approach (auto-configuration + starters) with LangChain's approach. Which is better suited for microservices architectures and why?
3. What are the risks of relying solely on external LLM API providers? How does the local Ollama approach mitigate them?
4. How does Spring AI's use of POJOs and records for structured output compare to working with raw JSON strings?

---

## 10. References

- Spring AI Project Page: <https://spring.io/projects/spring-ai>
- Spring AI Reference Documentation: <https://docs.spring.io/spring-ai/reference/>
- Spring AI GitHub: <https://github.com/spring-projects/spring-ai>
- LangChain: <https://www.langchain.com>
- LlamaIndex: <https://www.llamaindex.ai>
- Attention Is All You Need (Vaswani et al., 2017): <https://arxiv.org/abs/1706.03762>

---

**Next:** [Module 02 — Core AI Concepts in Spring AI →](02-core-concepts.md)