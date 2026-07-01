# Ollama y modelos locales

## Objetivo

Comprender como usar modelos locales con Ollama y que tradeoffs implica.

## Explicacion conceptual

Ollama permite ejecutar modelos de lenguaje y embeddings en una maquina local. Es muy util para docencia porque evita depender de una API cloud para cada practica. Tambien mejora privacidad cuando los datos no salen del entorno local.

Sus limitaciones son reales: modelos pequenos pueden razonar peor, seguir peor formatos JSON o responder mas lento si no hay GPU suficiente. Para produccion, hay que comparar costo, latencia, calidad y operaciones.

## Como se aplica en este proyecto

La configuracion por defecto usa:

```yaml
spring:
  ai:
    ollama:
      base-url: ${OLLAMA_BASE_URL:http://host.docker.internal:11434}
      chat:
        options:
          model: ${OLLAMA_CHAT_MODEL:qwen3:4b}
      embedding:
        options:
          model: ${OLLAMA_EMBEDDING_MODEL:nomic-embed-text}
```

Ejemplos de modelos para clase:

```bash
ollama pull qwen3:4b
ollama pull nomic-embed-text
```

Tambien se pueden probar modelos pequenos como `phi4-mini` si estan disponibles en el entorno.

## Diagrama

```mermaid
flowchart LR
    APP[Spring Boot] -->|HTTP| OLLAMA[Ollama :11434]
    OLLAMA --> CHAT[Chat model]
    OLLAMA --> EMB[Embedding model]
```

## Buenas practicas

- Usar `localhost` fuera de Docker y `host.docker.internal` desde contenedores.
- Descargar modelos antes de la clase.
- Medir latencia por endpoint.
- Mantener fallbacks si Ollama no esta levantado.

## Errores comunes

- Configurar `OLLAMA_BASE_URL=http://localhost:11434` dentro de Docker.
- Usar un modelo de chat como modelo de embeddings.
- Esperar calidad cloud de un modelo pequeno local.
- No revisar logs cuando el modelo no existe.

## Preguntas de repaso

1. Que ventajas tiene Ollama en educacion?
2. Que limita a un modelo local?
3. Por que `host.docker.internal` aparece en Docker Compose?

## Ejercicios sugeridos

1. Probar tags con Ollama apagado y encendido.
2. Cambiar el modelo de chat y comparar formato JSON.
