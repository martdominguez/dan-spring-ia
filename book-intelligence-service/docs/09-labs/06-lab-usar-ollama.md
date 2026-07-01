# Lab 06: Configurar Ollama

## Objetivo

Usar modelos locales para chat y embeddings.

## Requisitos previos

- Ollama instalado.
- Servicio detenido antes de cambiar variables.

## Comandos

```bash
ollama pull qwen3:4b
ollama pull nomic-embed-text
ollama list
```

Ejecutar local:

```bash
cd book-intelligence-service
OLLAMA_BASE_URL=http://localhost:11434 ./mvnw spring-boot:run
```

## Que observar

Tags y resumenes deberian intentar usar el modelo. Semantic search deberia usar embeddings reales si el modelo esta disponible.

## Preguntas para reflexionar

1. Que endpoints usan chat?
2. Que endpoints usan embeddings?

## Posibles errores

- Modelo no descargado.
- Ollama apagado.
- URL incorrecta dentro de Docker.

## Extensiones opcionales

- Probar `phi4-mini` u otro modelo pequeno.
- Medir tiempo de respuesta antes y despues.
