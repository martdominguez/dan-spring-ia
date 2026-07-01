# 06.01 - Spring AI

`book-intelligence-service` usa Spring AI `1.0.3`.

## Dependencias relevantes

En `pom.xml`:

- `spring-ai-starter-model-ollama`
- `spring-ai-starter-model-openai`
- `spring-ai-starter-mcp-server-webmvc`

## Chat estructurado

Clase: `StructuredAiClient`

Usa:

- `ObjectProvider<ChatClient.Builder>`
- `ObjectMapper`

Flujo:

1. Recibe `system` y `user`.
2. Agrega instruccion: `Return only valid JSON. Do not wrap it in Markdown.`
3. Llama al modelo con `ChatClient`.
4. Extrae JSON del contenido.
5. Devuelve `Optional<Map<String,Object>>`.

Si el modelo no esta disponible, devuelve `Optional.empty()`.

## Servicios que usan Spring AI

| Servicio | Funcion | Fallback |
|---|---|---|
| `TagGenerationService` | Genera tags en JSON. | Tags derivados de categorias y palabras `java`, `spring`, `kubernetes` en titulo. |
| `SummaryGenerationService` | Genera resumen, topicos, dificultad y audiencia. | Usa descripcion si existe o mensaje de no disponibilidad. |
| `EmbeddingService` | Usa `EmbeddingModel` para embeddings. | Vector hash deterministico de 128 dimensiones. |

## Configuracion Ollama

```yaml
spring:
  ai:
    ollama:
      base-url: ${OLLAMA_BASE_URL:http://host.docker.internal:11434}
      chat:
        enabled: ${OLLAMA_ENABLED:true}
        options:
          model: ${OLLAMA_CHAT_MODEL:qwen3:4b}
      embedding:
        enabled: ${OLLAMA_ENABLED:true}
        options:
          model: ${OLLAMA_EMBEDDING_MODEL:nomic-embed-text}
```

## Configuracion OpenAI

OpenAI esta empaquetado pero deshabilitado por defecto:

```yaml
spring:
  autoconfigure:
    exclude: ${SPRING_AUTOCONFIGURE_EXCLUDE:...OpenAi...}
  ai:
    openai:
      api-key: ${OPENAI_API_KEY:}
      chat:
        enabled: ${OPENAI_ENABLED:false}
```

Para usarlo, hay que ajustar `OPENAI_ENABLED`, `OPENAI_API_KEY` y las exclusiones.

## Conceptos demostrados

- Inyeccion opcional de modelos.
- Prompts con salida JSON estructurada.
- Fallbacks para clases sin dependencia obligatoria de IA.
- Diferencia entre generacion de texto y embeddings.
- Separacion entre inteligencia y persistencia.
