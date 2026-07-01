# Introduccion a Spring AI

## Objetivo

Entender que problema resuelve Spring AI y como se integra en una aplicacion Spring Boot.

## Explicacion conceptual

Spring AI ofrece abstracciones para trabajar con modelos de chat, modelos de embeddings, vector stores, prompts, salida estructurada y tools. Su valor principal es desacoplar el codigo de negocio del proveedor especifico. Una aplicacion puede comenzar con Ollama local y luego usar una API OpenAI-compatible cambiando configuracion.

Spring AI no convierte automaticamente una aplicacion en inteligente. Sigue siendo responsabilidad del backend controlar contexto, validar salidas y disenar prompts acotados.

## Como se aplica en este proyecto

El `pom.xml` incluye:

- `spring-ai-starter-model-ollama`.
- `spring-ai-starter-model-openai`.
- `spring-ai-starter-mcp-server-webmvc`.

El servicio usa Spring AI en tres areas:

- `StructuredAiClient` para chat y JSON.
- `EmbeddingService` para embeddings.
- `BookIntelligenceTools` para MCP tools.

## Diagrama

```mermaid
flowchart TD
    APP[Servicios Spring] --> CHAT[ChatClient]
    APP --> EMB[EmbeddingModel]
    APP --> MCP[MCP Tool annotations]
    CHAT --> OLLAMA[Ollama]
    CHAT --> OPENAI[OpenAI-compatible API]
    EMB --> OLLAMA
    EMB --> OPENAI
```

## Buenas practicas

- Tratar proveedores como infraestructura reemplazable.
- Encapsular llamadas de IA en servicios propios.
- Validar y parsear salidas.
- Tener fallback cuando no hay modelo disponible.

## Errores comunes

- Inyectar clientes de IA en controladores directamente.
- Confiar en texto libre cuando se necesita estructura.
- No limitar entrada enviada al modelo.
- Escribir tests que requieren un LLM real.

## Preguntas de repaso

1. Que abstrae Spring AI?
2. Que partes del proyecto usan modelos?
3. Por que sigue siendo necesaria la validacion de salida?

## Ejercicios sugeridos

1. Identificar dependencias Spring AI en el `pom.xml`.
2. Cambiar el modelo de chat con `OLLAMA_CHAT_MODEL`.
