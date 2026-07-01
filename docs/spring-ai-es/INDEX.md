# Índice — Spring AI

> **Spring AI 2.0.0** · Java 21 · Docker · material de referencia

## Módulos

### [00 — Panorama general](00-course-overview.md)
Objetivos técnicos, requisitos, herramientas, infraestructura Docker y convenciones.

### [01 — Introducción a IA generativa y Spring AI](01-intro-genai-spring-ai.md)
Qué es la IA generativa, LLMs, el desafío de integración con datos y APIs, historia del proyecto Spring AI, objetivos y comparación con ecosistemas Python como LangChain y LlamaIndex.

### [02 — Conceptos centrales de IA en Spring AI](02-core-concepts.md)
Tipos de modelos, prompts, templates, tokens, ventanas de contexto, embeddings, espacios vectoriales, salida estructurada y técnicas como fine-tuning, stuffing de prompts y tool calling.

### [03 — Primeros pasos: primera aplicación Spring AI](03-getting-started.md)
Bootstrap con Spring Initializr, dependencias, configuración, bean `ChatClient.Builder`, ejemplo de chat y Docker Compose compartido.

### [04 — Modelos de chat y API ChatClient](04-chat-models-chatclient.md)
API fluida de `ChatClient`, respuestas sincrónicas y streaming, texto de sistema, opciones de chat, características por proveedor y ejecución local con Ollama.

### [05 — Prompts e ingeniería de prompts](05-prompts-prompt-engineering.md)
Abstracciones `Prompt` y `Message`, templates con renderizado dinámico, roles system/user/assistant y patrones como few-shot, chain-of-thought y ReAct.

### [06 — Salida estructurada](06-structured-output.md)
Arquitectura de conversores, retornos tipados con `entity(Class)`, `BeanOutputConverter`, `MapOutputConverter`, `ListOutputConverter`, conversores personalizados y JSON Schema.

### [07 — Embeddings y bases vectoriales](07-embeddings-vector-databases.md)
Dimensionalidad, métricas de similitud, API `EmbeddingModel`, abstracción `VectorStore`, filtros de metadata y bases soportadas.

### [08 — Retrieval Augmented Generation (RAG)](08-rag.md)
Patrón RAG, pipeline ETL, particionado de documentos, `QuestionAnswerAdvisor`, `RetrievalAugmentationAdvisor` y flujo de recuperación.

### [09 — Tool Calling](09-tool-calling.md)
Extensión de LLMs con herramientas del lado cliente, anotación `@Tool`, API `ToolCallback`, flujo de ejecución y descubrimiento dinámico.

### [10 — Advisors](10-advisors.md)
Patrón Advisor, advisors incluidos, advisors recursivos, advisors personalizados y cadena de responsabilidad.

### [11 — Memoria de chat y estado conversacional](11-chat-memory.md)
Memoria en proceso y persistente, API `ChatMemory`, `MessageWindowChatMemory`, estrategias sensibles a tokens y repositorios JDBC/Cassandra.

### [12 — Multimodalidad](12-multimodality.md)
Entrada multimodal, objetos `Media`, modelos de visión, transcripción de audio, text-to-speech y generación de imágenes.

### [13 — Model Context Protocol (MCP)](13-mcp.md)
Arquitectura MCP, cliente MCP, servidor MCP, transportes STDIO/SSE/Streamable-HTTP, starters y anotaciones.

### [14 — Observabilidad](14-observability.md)
Integración con Micrometer, trazas y métricas para `ChatClient`, `VectorStore` y herramientas, OpenTelemetry, Zipkin y convenciones personalizadas.

### [15 — Evaluación y testing de modelos](15-evaluation-testing.md)
API `Evaluator`, evaluación por relevancia, fact-checking, LLM-as-a-Judge, Testcontainers y protección contra alucinaciones.

### [16 — Construcción de agentes de IA efectivos](16-agents.md)
Arquitecturas de agentes, flujos multi-paso, ReAct, combinación de RAG + herramientas + memoria y consideraciones de producción.

## Apéndices

### [Apéndice A — Guía de proveedores](appendix-a-providers.md)
Configuración rápida para proveedores de modelos de chat, embeddings, imagen, audio y moderación.

### [Apéndice B — Guía de vector stores](appendix-b-vector-stores.md)
Configuración rápida por vector store, métricas de similitud y estrategias de indexación.

## Orden sugerido de lectura

**Base:** 00 → 01 → 02 → 03 → 04 → 05 → 06

**Intermedio:** 07 → 08 → 09 → 10 → 11

**Avanzado:** 12 → 13 → 14 → 15 → 16

**Referencia:** apéndices A y B según necesidad.
