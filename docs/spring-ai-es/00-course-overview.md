# Módulo 00 — Panorama general

> **Spring AI 2.0.0** · Java 21 · Docker · referencia técnica

## 1. Objetivos técnicos

Después de estudiar este material deberías poder:

1. Explicar la arquitectura y los principios de diseño de Spring AI dentro del ecosistema Spring.
2. Diseñar aplicaciones de IA generativa con `ChatClient`, templates de prompts y salida estructurada.
3. Construir pipelines RAG con bases vectoriales e ingesta ETL de documentos.
4. Integrar tool calling para conectar LLMs con APIs, bases de datos y sistemas externos.
5. Aplicar la API de Advisors para encapsular patrones repetidos como guardrails, memoria y RAG.
6. Implementar agentes conversacionales con estado y persistencia de memoria.
7. Crear aplicaciones multimodales con visión, audio y generación de imágenes.
8. Integrar Model Context Protocol (MCP) para interoperabilidad de herramientas.
9. Instrumentar aplicaciones de IA con Micrometer, OpenTelemetry, Zipkin y métricas.
10. Evaluar respuestas de modelos por relevancia, factualidad y alucinaciones.
11. Diseñar agentes end-to-end que combinen RAG, herramientas y memoria.

## 2. Metodología de estudio

El material sigue un ciclo **concepto → código → práctica opcional**:

| Fase | Descripción |
|------|-------------|
| Concepto | Fundamentos, arquitectura y decisiones de diseño |
| Código | Fragmentos Java 21 anotados y ejecutables |
| Práctica opcional | Ejercicios guiados con infraestructura Docker |
| Referencias | Documentación oficial y lecturas adicionales |

Cada módulo se apoya en los anteriores. El objetivo es construir criterio técnico y ejemplos reutilizables, no cumplir con requisitos académicos.

## 3. Requisitos previos

### 3.1 Conocimiento

- Programación sólida en **Java**: streams, lambdas, records, genéricos.
- Fundamentos de **Spring Boot 3.x**: DI, auto-configuración, `@RestController`, `application.yml`.
- Diseño de **APIs REST** y semántica HTTP.
- Conocimientos básicos de bases relacionales: SQL y JPA.
- Conceptos introductorios de **machine learning / NLP**: modelo, entrenamiento, inferencia y embeddings.
- Uso de **Maven** o **Gradle**.
- Uso básico de **Docker** y `docker compose`.

### 3.2 Software

| Software | Versión | Propósito |
|----------|---------|-----------|
| JDK | 21+ LTS | Runtime Java |
| Docker | 25+ | Contenedores |
| Docker Compose | v2+ | Orquestación local |
| Maven | 3.9+ o wrapper | Build |
| IDE | IntelliJ IDEA, VS Code o Eclipse | Desarrollo |
| Git | 2.40+ | Control de versiones |
| curl / HTTPie | cualquiera | Pruebas HTTP |

> No se requieren cuentas cloud para los ejemplos principales. Se usa **Ollama** en Docker para modelos locales de chat y embeddings. OpenAI u otros proveedores cloud son opcionales.

### 3.3 Verificación del entorno

```bash
java -version
docker --version
docker compose version
mvn -version
```

## 4. Herramientas

### 4.1 Docker Desktop / Colima

Verificar que Docker esté corriendo:

```bash
docker info
```

En macOS, Colima puede usarse como alternativa liviana:

```bash
brew install colima
colima start --cpu 4 --memory 8
```

### 4.2 Infraestructura compartida con Docker Compose

Los ejemplos usan un `docker-compose.yml` compartido que se introduce en el [Módulo 03](03-getting-started.md) y se extiende en módulos posteriores.

| Servicio | Imagen | Propósito | Módulos |
|----------|--------|-----------|---------|
| Ollama | `ollama/ollama` | LLM local y embeddings | 03-16 |
| PostgreSQL + PGvector | `pgvector/pgvector:pg17` | Base vectorial | 07, 08, 11 |
| Redis | `redis/redis-stack` | Vector store y memoria | 07, 11 |
| Chroma | `chromadb/chroma` | Base vectorial alternativa | 07, 08 |
| Zipkin | `openzipkin/zipkin` | UI de tracing | 14 |
| Prometheus | `prom/prometheus` | Recolección de métricas | 14 |
| Grafana | `grafana/grafana` | Visualización de métricas | 14 |

### 4.3 Modelos locales con Ollama

```bash
# Modelo de chat liviano
docker exec -it ollama ollama pull llama3.2

# Modelo de embeddings
docker exec -it ollama ollama pull nomic-embed-text

# Modelo alternativo de mayor calidad
docker exec -it ollama ollama pull qwen2.5:7b
```

Los modelos se descargan una vez y quedan cacheados en el volumen Docker de Ollama.

## 5. Estructura recomendada del proyecto

```text
spring-ai-reference/
├── docker-compose.yml
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── edu/university/springai/
│   │   │       ├── Application.java
│   │   │       ├── config/
│   │   │       ├── controllers/
│   │   │       ├── services/
│   │   │       ├── tools/
│   │   │       ├── advisors/
│   │   │       └── models/
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── prompts/
│   │       └── docs/
│   └── test/
│       └── java/
└── docs/
    ├── README.md
    ├── INDEX.md
    └── ...
```

## 6. Convenciones

| Convención | Valor |
|------------|-------|
| Java | 21 LTS |
| Spring Boot | 3.4.x |
| Spring AI | 2.0.0 |
| Build | Maven con `./mvnw` |
| Configuración | `application.yml` |
| Proveedor LLM por defecto | Ollama local |
| Vector store por defecto | PGvector |
| Testing | JUnit 5, Spring Boot Test, Testcontainers |
| DTOs | Records de Java |

## 7. Recursos

- Spring AI Reference: <https://docs.spring.io/spring-ai/reference/>
- Spring AI API Docs: <https://docs.spring.io/spring-ai/api/>
- Spring Boot Reference: <https://docs.spring.io/spring-boot/>
- Spring Initializr: <https://start.spring.io/>
- Awesome Spring AI: <https://github.com/spring-ai-community/awesome-spring-ai>
- Spring AI GitHub: <https://github.com/spring-projects/spring-ai>
- Ollama: <https://ollama.com>

## 8. Secuencia sugerida

| Paso | Módulos | Tema |
|------|---------|------|
| 1 | 00, 01 | Panorama e introducción |
| 2 | 02, 03 | Conceptos y primera aplicación |
| 3 | 04, 05, 06 | Chat, prompts y salida estructurada |
| 4 | 07, 08 | Embeddings y RAG |
| 5 | 09, 10, 11 | Herramientas, advisors y memoria |
| 6 | 12, 13, 14 | Multimodalidad, MCP y observabilidad |
| 7 | 15, 16 | Evaluación técnica y agentes |

---

**Siguiente:** [Módulo 01 — Introducción a IA generativa y Spring AI →](01-intro-genai-spring-ai.md)
