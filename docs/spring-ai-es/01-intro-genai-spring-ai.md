# Módulo 01 — Introducción a IA generativa y Spring AI

> **Spring AI 2.0.0** · Java 21 · Docker

## 1. Qué es la IA generativa

La **IA generativa** agrupa sistemas capaces de producir contenido nuevo: texto, imágenes, audio, código u otros medios a partir de instrucciones del usuario. A diferencia de modelos tradicionales que clasifican o predicen etiquetas fijas, los modelos generativos producen salidas nuevas basadas en patrones aprendidos de grandes conjuntos de datos.

### 1.1 Large Language Models

Los **Large Language Models (LLMs)** son redes neuronales entrenadas sobre enormes corpus de texto para predecir el siguiente token de una secuencia. La arquitectura Transformer permitió entrenar modelos a gran escala y habilitó familias como GPT, Claude, Llama y Mistral.

| Propiedad | Descripción |
|-----------|-------------|
| Preentrenados | Aprenden patrones generales antes de usarse en aplicaciones |
| Propósito general | Resuelven tareas variadas sin entrenamiento específico por tarea |
| Afinados por instrucciones | Siguen instrucciones humanas mediante técnicas como RLHF o DPO |
| Sensibles al contexto | Procesan entradas dentro de una ventana de contexto |
| Probabilísticos | Generan token por token con cierto grado de no determinismo |

### 1.2 Más allá del texto

| Modalidad | Entrada | Salida | Ejemplos |
|-----------|---------|--------|----------|
| Texto → texto | Prompt textual | Respuesta textual | GPT, Claude, Llama |
| Texto → imagen | Prompt textual | Imagen | DALL·E, Stable Diffusion |
| Imagen → texto | Imagen + prompt | Descripción o análisis | Modelos de visión |
| Audio → texto | Archivo de audio | Transcripción | Whisper |
| Texto → audio | Texto | Voz sintetizada | TTS |

Spring AI ofrece abstracciones para estas modalidades.

## 2. El desafío de integración

Un LLM aislado es potente, pero limitado:

- No conoce datos privados de la organización.
- No consulta información en tiempo real.
- No conserva estado entre llamadas salvo que la aplicación lo haga.
- No ejecuta acciones por sí mismo.

Spring AI ataca estas limitaciones con abstracciones de aplicación:

```text
Aplicación Spring Boot
├── ChatClient          -> conversación con modelos
├── VectorStore         -> RAG sobre documentos propios
├── Tools               -> llamadas a APIs y servicios
├── ChatMemory          -> estado conversacional
├── Advisors            -> patrones reutilizables
└── Auto-configuración  -> integración idiomática con Spring
```

## 3. Qué es Spring AI

**Spring AI** es un framework de ingeniería de IA para el ecosistema Java. Aplica principios habituales de Spring al dominio de IA: portabilidad, diseño modular, auto-configuración y POJOs como bloques de construcción.

### 3.1 Principios de diseño

| Principio | En la práctica |
|-----------|----------------|
| Portabilidad | Cambiar de OpenAI a Ollama, Anthropic u otro proveedor con pocos cambios |
| Modularidad | Chat, embeddings, vector stores y tools viven en módulos separados |
| POJOs | Salida estructurada a records/POJOs y tools como métodos Java |
| Convención sobre configuración | Spring Boot crea beans por defecto y permite override |
| Testeabilidad | Evaluadores e integración con Testcontainers |

### 3.2 Funcionalidades principales

- **Chat Client API**: API fluida similar a `RestClient` y `WebClient`.
- **Soporte de modelos**: chat, embeddings, imagen, audio y moderación.
- **Portabilidad de proveedores**: OpenAI, Anthropic, Google, Amazon Bedrock, Ollama, Mistral, Azure OpenAI y otros.
- **Salida estructurada**: mapeo de respuestas a POJOs y records.
- **Bases vectoriales**: PGvector, Redis, Chroma, Milvus, Pinecone, Weaviate, Neo4j y más.
- **Tool Calling**: exposición de métodos Java como herramientas invocables por el modelo.
- **Advisors**: encapsulación de RAG, guardrails, memoria y otros patrones.
- **Memoria de chat**: repositorios en memoria, JDBC y Cassandra.
- **MCP**: cliente y servidor para Model Context Protocol.
- **Observabilidad**: métricas y trazas con Micrometer.
- **Pipeline ETL**: extracción, transformación y carga de documentos.
- **Evaluación de modelos**: utilidades para evaluar contenido generado.

## 4. Spring AI frente a ecosistemas Python

Spring AI se inspira en proyectos como LangChain y LlamaIndex, pero no es un port directo. Reinterpreta esos conceptos de forma idiomática para Java y Spring.

| Aspecto | Python | Spring AI |
|---------|--------|-----------|
| Lenguaje | Python | Java 21 |
| Framework | Independiente o propio | Spring Boot |
| Configuración | Manual o específica | Spring IoC + auto-configuración |
| Estilo de API | Cadenas de objetos | `ChatClient` fluido |
| Tipado | Dinámico | Estático, records y genéricos |
| Integración enterprise | Plugins | Spring Security, Data, Cloud |
| Deploy | uvicorn/gunicorn | JVM, Tomcat/Netty, GraalVM native |
| Observabilidad | Herramientas externas | Micrometer y OpenTelemetry |

## 5. Arquitectura conceptual

```text
Application Layer
├── ChatClient
├── Advisors
├── Memory
└── Tool Calling

Abstraction Layer
├── ChatModel
├── EmbeddingModel
├── VectorStore
└── ETL Pipeline

Implementation Layer
├── Chat: OpenAI, Ollama, Anthropic
├── Embeddings: OpenAI, Ollama, Azure
├── Vector: PGvector, Redis, Chroma
├── Image: OpenAI, Stability, Azure
└── Audio: OpenAI, ElevenLabs
```

### Abstracciones clave

| Abstracción | Interfaz | Propósito |
|-------------|----------|-----------|
| `ChatModel` | `org.springframework.ai.chat.model.ChatModel` | Enviar prompts y recibir respuestas |
| `EmbeddingModel` | `org.springframework.ai.embedding.model.EmbeddingModel` | Generar embeddings desde texto |
| `VectorStore` | `org.springframework.ai.vectorstore.VectorStore` | Guardar y buscar vectores con metadata |
| `ChatClient` | `org.springframework.ai.chat.client.ChatClient` | API fluida sobre `ChatModel` |
| `ToolCallback` | `org.springframework.ai.tool.ToolCallback` | Definir herramientas invocables por el modelo |

## 6. Starters de Spring Boot

Spring AI sigue el patrón de starters. Cada proveedor o vector store tiene un starter propio:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-ollama</artifactId>
</dependency>
```

Los starters habilitan auto-configuración, propiedades `spring.ai.*` y beans listos para inyectar.

## 7. Ideas clave

- Spring AI lleva patrones de integración con IA al estilo Spring.
- La aplicación sigue siendo responsable de datos, estado, seguridad y acciones.
- `ChatClient`, `VectorStore`, tools, advisors y memoria son las piezas centrales.
- Ollama permite experimentar localmente; los proveedores cloud se integran con el mismo modelo de programación.

---

**Siguiente:** [Módulo 02 — Conceptos centrales de IA en Spring AI →](02-core-concepts.md)
