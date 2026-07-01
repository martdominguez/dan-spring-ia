# Module 00 — Course Overview

> **Spring AI 2.0.0** · Java 21 · Docker · Advanced Computer Science

---

## 1. Course Objectives

By the end of this course, you will be able to:

1. **Explain** the architecture and design principles of Spring AI within the broader Spring ecosystem.
2. **Design** and implement Generative AI applications using the `ChatClient` API, prompt templates, and structured output.
3. **Build** Retrieval Augmented Generation (RAG) pipelines with vector databases and ETL document ingestion.
4. **Develop** tool-calling (function-calling) integrations that connect LLMs to external systems and APIs.
5. **Apply** the Advisors API to encapsulate recurring GenAI patterns (guardrails, memory, RAG).
6. **Implement** stateful conversational agents with chat memory persistence.
7. **Create** multimodal applications (vision, audio, image generation).
8. **Integrate** the Model Context Protocol (MCP) for tool interoperability.
9. **Instrument** AI applications with observability (Micrometer, OpenTelemetry, Zipkin).
10. **Evaluate** model responses for relevance, factual correctness, and hallucinations.
11. **Architect** end-to-end AI agents combining RAG, tools, and memory.

---

## 2. Methodology

The course follows a **theory → code → lab** cycle:

| Phase | Description |
|-------|-------------|
| **Theory** | Concepts, architecture diagrams, design rationale |
| **Code Examples** | Annotated, runnable Java 21 code snippets |
| **Hands-on Lab** | Step-by-step exercise with Docker-based infrastructure |
| **References** | Links to official documentation and further reading |

Each module builds on the previous one. Labs are cumulative — by the end, you will have a complete, production-grade AI application.

---

## 3. Evaluation Criteria

| Component | Weight | Description |
|-----------|--------|-------------|
| Lab assignments | 40% | Weekly Docker-based labs (modules 03–16) |
| Mid-term project | 20% | RAG + tool-calling application (after module 09) |
| Capstone project | 30% | Full-featured AI agent (module 16) |
| Participation | 10% | Code reviews, discussions, documentation contributions |

---

## 4. Prerequisites

### 4.1 Knowledge

- Solid **Java** programming (streams, lambdas, records, generics)
- **Spring Boot 3.x** fundamentals (DI, auto-configuration, `@RestController`, `application.properties`)
- **REST API** design principles and HTTP semantics
- Basic **relational database** knowledge (SQL, JPA)
- Introductory **machine learning / NLP** concepts (what is a model, training vs. inference, embeddings at a high level)
- Familiarity with **Maven** or **Gradle** build tools
- Basic **Docker** usage (building images, `docker compose`)

### 4.2 Software Requirements

| Software | Version | Purpose |
|----------|---------|---------|
| **JDK** | 21+ (LTS) | Java runtime |
| **Docker** | 25+ | Container runtime |
| **Docker Compose** | v2+ | Multi-container orchestration |
| **Maven** | 3.9+ (or use wrapper) | Build tool |
| **IDE** | IntelliJ IDEA (recommended), VS Code, or Eclipse | Development |
| **Git** | 2.40+ | Version control |
| **curl** / **HTTPie** | any | API testing |

> **Note:** No cloud accounts are required for core labs. We use **Ollama** running in Docker for local LLM and embedding models. An OpenAI API key is optional for advanced provider-specific labs.

### 4.3 Verify Your Environment

```bash
# Java 21
java -version
# Expected: openjdk version "21" or similar

# Docker
docker --version
docker compose version

# Maven (optional if using wrapper)
mvn -version
```

---

## 5. Tooling Setup

### 5.1 Docker Desktop / Colima

Ensure Docker is running:

```bash
docker info
```

If using **Colima** (lightweight alternative on macOS):

```bash
brew install colima
colima start --cpu 4 --memory 8
```

### 5.2 Shared Docker Compose Infrastructure

Throughout this course, we use a shared `docker-compose.yml` that provisions all infrastructure services. The full file is introduced in [Module 03](03-getting-started.md) and extended in later modules.

The services include:

| Service | Image | Purpose | Modules |
|---------|-------|---------|---------|
| **Ollama** | `ollama/ollama` | Local LLM + embedding server | 03–16 |
| **PostgreSQL + PGvector** | `pgvector/pgvector:pg17` | Vector database | 07, 08, 11 |
| **Redis** | `redis/redis-stack` | Vector store + chat memory | 07, 11 |
| **Chroma** | `chromadb/chroma` | Vector database (alternative) | 07, 08 |
| **Zipkin** | `openzipkin/zipkin` | Distributed tracing UI | 14 |
| **Prometheus** | `prom/prometheus` | Metrics collection | 14 |
| **Grafana** | `grafana/grafana` | Metrics visualization | 14 |

### 5.3 Pulling Local Models for Ollama

Once Ollama is running in Docker, pull the models we will use throughout the course:

```bash
# Chat model (lightweight, runs on most laptops)
docker exec -it ollama ollama pull llama3.2

# Embedding model
docker exec -it ollama ollama pull nomic-embed-text

# Alternative chat model (larger, better quality)
docker exec -it ollama ollama pull qwen2.5:7b
```

> These models are downloaded once and cached in the Ollama Docker volume.

---

## 6. Course Repository Structure

The recommended project structure for labs:

```
spring-ai-course/
├── docker-compose.yml          # Shared infrastructure
├── pom.xml                     # Maven parent POM
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── edu/
│   │   │       └── university/
│   │   │           └── springai/
│   │   │               ├── Application.java
│   │   │               ├── config/
│   │   │               ├── controllers/
│   │   │               ├── services/
│   │   │               ├── tools/
│   │   │               ├── advisors/
│   │   │               └── models/
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── prompts/
│   │       └── docs/          # Documents for RAG labs
│   └── test/
│       └── java/
└── docs/                       # This course material
    ├── README.md
    ├── INDEX.md
    ├── 00-course-overview.md
    ├── 01-intro-genai-spring-ai.md
    └── ...
```

---

## 7. Conventions

| Convention | Example |
|------------|---------|
| Java version | 21 (LTS) — records, sealed classes, pattern matching, virtual threads |
| Spring Boot | 3.4.x |
| Spring AI | 2.0.0 |
| Build tool | Maven (with wrapper `./mvnw`) |
| Configuration | `application.yml` (preferred over `.properties`) |
| LLM provider (default) | Ollama (local, Docker) |
| Vector store (default) | PGvector (PostgreSQL in Docker) |
| Testing | JUnit 5, Spring Boot Test, Testcontainers |
| JDK features | Records for DTOs, sealed interfaces for domain models, pattern matching for switch |

---

## 8. Resources

### Official Documentation
- Spring AI Reference: <https://docs.spring.io/spring-ai/reference/>
- Spring AI API Docs: <https://docs.spring.io/spring-ai/api/>
- Spring Boot Reference: <https://docs.spring.io/spring-boot/>
- Spring Initializr: <https://start.spring.io/>

### Community Resources
- Awesome Spring AI: <https://github.com/spring-ai-community/awesome-spring-ai>
- Spring AI GitHub: <https://github.com/spring-projects/spring-ai>
- Ollama: <https://ollama.com>

### Recommended Reading
- *Designing Machine Learning Systems* — Chip Huyen
- *Prompt Engineering Guide* — <https://www.promptingguide.ai>
- *Attention Is All You Need* — Vaswani et al. (2017)

---

## 9. Schedule (Suggested)

| Week | Module | Topic |
|------|--------|-------|
| 1 | 00, 01 | Overview, Intro to GenAI & Spring AI |
| 2 | 02, 03 | Core Concepts, Getting Started |
| 3 | 04 | Chat Models & ChatClient API |
| 4 | 05, 06 | Prompts, Structured Output |
| 5 | 07 | Embeddings & Vector Databases |
| 6 | 08 | RAG |
| 7 | 09 | Tool Calling |
| 8 | — | Mid-term project work |
| 9 | 10, 11 | Advisors, Chat Memory |
| 10 | 12 | Multimodality |
| 11 | 13 | MCP |
| 12 | 14 | Observability |
| 13 | 15 | Evaluation & Testing |
| 14–15 | 16 | Capstone: AI Agents |

---

**Next:** [Module 01 — Introduction to Generative AI & the Spring AI Project →](01-intro-genai-spring-ai.md)