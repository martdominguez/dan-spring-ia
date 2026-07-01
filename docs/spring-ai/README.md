# Spring AI — Building Intelligent Applications with the Spring Framework

> A university-level course for advanced Computer Science students covering the **Spring AI** framework (version 2.0.0).

## About This Course

This course teaches you how to build production-grade Generative AI applications using the Spring Framework's AI module — **Spring AI**. You will learn how to integrate Large Language Models (LLMs), vector databases, tool calling, RAG pipelines, agents, and observability into Spring Boot applications.

The course is designed for advanced Computer Science students who already have a working knowledge of Java, Spring Boot, and REST API development. All examples and labs run on **Java 21** and use **Docker containers** for infrastructure services (databases, model servers, observability stacks, etc.), so no external cloud accounts are required for the core labs.

## Prerequisites

- **Java 21+** installed and configured
- **Docker** and **Docker Compose** (Docker Desktop or Colima)
- Familiarity with **Spring Boot 3.x** (dependency injection, auto-configuration, REST controllers)
- Basic understanding of **REST API** design and HTTP
- Introductory knowledge of **machine learning / NLP concepts** (what is a model, training, inference)
- An IDE: IntelliJ IDEA (recommended), VS Code, or Eclipse
- (Optional) An OpenAI API key for cloud-based model labs — alternatives using **Ollama** (local) are provided

## Course Structure

| Module | Title | Focus |
|--------|-------|-------|
| 00 | Course Overview | Logistics, tooling, Docker setup |
| 01 | Introduction to Generative AI & Spring AI | Landscape, project goals, architecture |
| 02 | Core AI Concepts in Spring AI | Models, prompts, tokens, embeddings, structured output |
| 03 | Getting Started: Your First Spring AI Application | Project bootstrap, configuration, hello world |
| 04 | Chat Models and the ChatClient API | Fluent API, streaming, provider comparison |
| 05 | Prompts and Prompt Engineering | Templates, roles, engineering patterns |
| 06 | Structured Output | POJO mapping, converters, JSON schemas |
| 07 | Embeddings and Vector Databases | Vector stores, similarity search, metadata filtering |
| 08 | Retrieval Augmented Generation (RAG) | ETL pipeline, chunking, QuestionAnswerAdvisor |
| 09 | Tool Calling (Function Calling) | @Tool, ToolCallback, dynamic discovery |
| 10 | Advisors API | Interceptors, custom advisors, chain of responsibility |
| 11 | Chat Memory and Conversation State | In-memory, JDBC, message window strategies |
| 12 | Multimodality | Vision, audio transcription, TTS, image generation |
| 13 | Model Context Protocol (MCP) | Client/server architecture, transports, annotations |
| 14 | Observability | Micrometer, tracing, metrics, OpenTelemetry |
| 15 | Model Evaluation and Testing | Evaluator API, LLM-as-a-Judge, Testcontainers |
| 16 | Building Effective AI Agents | Agent architectures, capstone project |
| A | Provider Reference Guide | All model providers, quick-start configs |
| B | Vector Store Reference Guide | All vector stores, quick-start configs |
| C | Glossary | Key terminology |

## How to Use This Material

Each module follows a consistent structure:

1. **Theory** — Concepts, architecture diagrams, and design rationale
2. **Code Examples** — Annotated, runnable Java 21 code snippets
3. **Hands-on Lab** — A step-by-step exercise with Docker-based infrastructure
4. **References** — Links to official documentation and further reading

Start with `INDEX.md` for the full syllabus, then proceed module by module.

## Docker-Based Infrastructure

All labs use Docker Compose to provision infrastructure. A shared `docker-compose.yml` is provided in Module 03 and extended throughout the course. Services include:

- **Ollama** — local LLM and embedding model server (no API keys needed)
- **PostgreSQL + PGvector** — vector database for RAG labs
- **Redis** — vector store and chat memory alternatives
- **Zipkin** — distributed tracing for observability labs
- **Chroma** — vector database alternative

## Quick Start

```bash
# 1. Verify Java 21
java -version

# 2. Verify Docker
docker --version && docker compose version

# 3. Start the shared infrastructure
docker compose up -d

# 4. Clone or download this course material and open in your IDE
```

See [Module 03 — Getting Started](03-getting-started.md) for the full setup walkthrough.

## License

This course material is provided for educational use.

---

[Full Syllabus →](INDEX.md)