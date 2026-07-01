# Spring AI — Construcción de aplicaciones inteligentes con Spring Framework

> Material de referencia en español sobre **Spring AI** 2.0.0, Java 21 y Docker.

## Acerca de este material

Este material explica cómo construir aplicaciones de IA generativa listas para producción usando el módulo de IA del ecosistema Spring: **Spring AI**. Cubre integración con modelos de lenguaje, bases vectoriales, llamadas a herramientas, pipelines RAG, agentes, memoria conversacional y observabilidad en aplicaciones Spring Boot.

Está pensado para personas con experiencia previa en Java, Spring Boot y desarrollo de APIs REST. Los ejemplos usan **Java 21** y servicios de infraestructura en **contenedores Docker**, por lo que el recorrido principal puede ejecutarse localmente con Ollama y sin cuentas cloud obligatorias.

## Requisitos previos

- **Java 21+** instalado y configurado.
- **Docker** y **Docker Compose**.
- Conocimientos de **Spring Boot 3.x**: inyección de dependencias, auto-configuración y controladores REST.
- Nociones de diseño de **APIs REST** y HTTP.
- Conceptos introductorios de **machine learning / NLP**: modelo, entrenamiento, inferencia y embeddings.
- Un IDE: IntelliJ IDEA, VS Code o Eclipse.
- Opcional: una API key de OpenAI para probar proveedores cloud; las alternativas locales con **Ollama** están incluidas.

## Estructura

| Módulo | Título | Foco |
|--------|--------|------|
| 00 | Panorama general | Objetivos, herramientas, Docker y convenciones |
| 01 | Introducción a IA generativa y Spring AI | LLMs, arquitectura y objetivos del proyecto |
| 02 | Conceptos centrales | Modelos, prompts, tokens, embeddings y salida estructurada |
| 03 | Primeros pasos | Bootstrap, configuración y primer chat |
| 04 | Modelos de chat y ChatClient | API fluida, streaming y proveedores |
| 05 | Prompts e ingeniería de prompts | Templates, roles y patrones |
| 06 | Salida estructurada | Mapeo a POJOs, conversores y JSON Schema |
| 07 | Embeddings y bases vectoriales | Vector stores, similitud y filtros |
| 08 | RAG | Ingesta, chunking y recuperación aumentada |
| 09 | Tool Calling | `@Tool`, `ToolCallback` y descubrimiento dinámico |
| 10 | Advisors | Interceptores, advisors personalizados y cadena de responsabilidad |
| 11 | Memoria de chat | Estado conversacional en memoria y persistente |
| 12 | Multimodalidad | Visión, audio, TTS e imágenes |
| 13 | MCP | Model Context Protocol, cliente, servidor y transportes |
| 14 | Observabilidad | Micrometer, trazas, métricas y OpenTelemetry |
| 15 | Evaluación y testing de modelos | `Evaluator`, LLM-as-a-Judge y Testcontainers |
| 16 | Agentes de IA | Arquitecturas, RAG + herramientas + memoria |
| A | Guía de proveedores | Configuraciones rápidas por proveedor |
| B | Guía de vector stores | Configuraciones rápidas por base vectorial |

## Cómo usarlo

Cada documento combina explicación conceptual, fragmentos de código Java 21 y referencias oficiales. Para una lectura ordenada, empezar por [INDEX.md](INDEX.md) y avanzar módulo por módulo. Para consulta puntual, usar los apéndices como referencia rápida.

## Infraestructura con Docker

Los ejemplos usan Docker Compose para levantar servicios locales:

- **Ollama**: servidor local de LLMs y embeddings.
- **PostgreSQL + PGvector**: base vectorial para RAG.
- **Redis**: vector store y alternativa para memoria conversacional.
- **Chroma**: base vectorial alternativa.
- **Zipkin**: trazas distribuidas.
- **Prometheus** y **Grafana**: métricas y visualización.

## Inicio rápido

```bash
# Verificar Java 21
java -version

# Verificar Docker
docker --version
docker compose version

# Levantar infraestructura compartida
docker compose up -d
```

Ver [Módulo 03 — Primeros pasos](03-getting-started.md) para el recorrido completo.

## Licencia

Material provisto para uso educativo y de estudio.

---

[Índice completo →](INDEX.md)
