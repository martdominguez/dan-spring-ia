# Course Index — Spring AI

> **Spring AI 2.0.0** · Java 21 · Docker-based labs · Advanced Computer Science

---

## Modules

### [00 — Course Overview](00-course-overview.md)
Course objectives, methodology, evaluation criteria, prerequisites, tooling, and Docker setup.

### [01 — Introduction to Generative AI & the Spring AI Project](01-intro-genai-spring-ai.md)
What is Generative AI? LLMs, the model landscape, the AI integration challenge, Spring AI project history, goals, and comparison with Python ecosystems (LangChain, LlamaIndex).

### [02 — Core AI Concepts in Spring AI](02-core-concepts.md)
AI model types (chat, embedding, image, audio, moderation), prompts and templates, tokens and context windows, embeddings and vector spaces, structured output, and technique overview (fine-tuning vs. prompt stuffing vs. tool calling).

### [03 — Getting Started: Your First Spring AI Application](03-getting-started.md)
Bootstrapping via Spring Initializr, dependencies and configuration, the `ChatClient.Builder` bean, complete "Hello World" chat example, and the shared Docker Compose setup.

### [04 — Chat Models and the ChatClient API](04-chat-models-chatclient.md)
The `ChatClient` fluent API, synchronous vs. streaming responses, default system text, chat options, model-specific features, provider comparison, and local model execution with Ollama.

### [05 — Prompts and Prompt Engineering](05-prompts-prompt-engineering.md)
`Prompt` and `Message` abstractions, prompt templates with dynamic rendering, prompt engineering patterns (chain-of-thought, few-shot, ReAct), system/user/assistant roles, and lab.

### [06 — Structured Output](06-structured-output.md)
Structured Output Converter architecture, `entity(Class)` typed returns, `BeanOutputConverter` / `MapOutputConverter` / `ListOutputConverter`, custom converters, JSON schema generation, and lab.

### [07 — Embeddings and Vector Databases](07-embeddings-vector-databases.md)
Embedding concepts (dimensionality, similarity metrics), `EmbeddingModel` API, `VectorStore` abstraction, metadata filtering, supported databases (PGvector, Redis, Chroma, etc.), and lab.

### [08 — Retrieval Augmented Generation (RAG)](08-rag.md)
RAG pattern and workflow, ETL pipeline (DocumentReader / DocumentTransformer / DocumentWriter), document splitting strategies, `QuestionAnswerAdvisor`, `RetrievalAugmentationAdvisor`, and lab.

### [09 — Tool Calling (Function Calling)](09-tool-calling.md)
Extending LLMs with client-side tools, `@Tool` annotation, `ToolCallback` API, execution flow, dynamic tool discovery, and lab.

### [10 — Advisors API](10-advisors.md)
The Advisor pattern, built-in advisors, recursive advisors, creating custom advisors, chain of responsibility, and lab.

### [11 — Chat Memory and Conversation State](11-chat-memory.md)
In-memory vs. persistent memory, `ChatMemory` API, `MessageWindowChatMemory`, token-aware strategies, JDBC/Cassandra repositories, and lab.

### [12 — Multimodality](12-multimodality.md)
Multimodal input (text + image + audio), `Media` objects, vision models, audio transcription, text-to-speech, image generation, and lab.

### [13 — Model Context Protocol (MCP)](13-mcp.md)
MCP architecture, MCP Client (consuming external servers), MCP Server (exposing Spring services), boot starters for STDIO/SSE/Streamable-HTTP, annotations, and lab.

### [14 — Observability](14-observability.md)
Micrometer integration, tracing and metrics for ChatClient/VectorStore/tools, OpenTelemetry/Zipkin, custom observation conventions, and lab.

### [15 — Model Evaluation and Testing](15-evaluation-testing.md)
`Evaluator` API, relevance-based evaluation, fact-checking, LLM-as-a-Judge, Testcontainers, hallucination guarding, and lab.

### [16 — Building Effective AI Agents](16-agents.md)
Agent architectures (single-agent, multi-step, ReAct), combining RAG + tools + memory, production considerations, and capstone project.

---

## Appendices

### [Appendix A — Provider Reference Guide](appendix-a-providers.md)
Quick-start configuration for each chat, embedding, image, audio, and moderation model provider.

### [Appendix B — Vector Store Reference Guide](appendix-b-vector-stores.md)
Quick-start configuration for each vector store provider, similarity metrics, and indexing strategies.

### [Appendix C — Glossary](appendix-c-glossary.md)
Key terminology: LLM, token, embedding, vector, RAG, advisor, MCP, guardrail, hallucination, context window, etc.

---

## Recommended Reading Order

**Beginner path:** 00 → 01 → 02 → 03 → 04 → 05 → 06

**Intermediate path:** + 07 → 08 → 09 → 10 → 11

**Advanced path:** + 12 → 13 → 14 → 15 → 16

**Reference:** Appendices A, B, C as needed throughout.