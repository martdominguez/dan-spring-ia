# 06.03 - Ollama

Ollama se usa desde `book-intelligence-service` como proveedor local por defecto para Spring AI.

## Modelos configurados

Defaults:

```bash
OLLAMA_CHAT_MODEL=qwen3:4b
OLLAMA_EMBEDDING_MODEL=nomic-embed-text
OLLAMA_BASE_URL=http://host.docker.internal:11434
```

## Instalar modelos

```bash
ollama pull qwen3:4b
ollama pull nomic-embed-text
```

## Ejecutar Ollama local

```bash
ollama serve
```

## Ejecutar inteligencia contra Ollama local

```bash
cd book-intelligence-service
BOOK_CATALOG_SERVICE_URL=http://localhost:8080 \
OLLAMA_BASE_URL=http://localhost:11434 \
./mvnw spring-boot:run
```

## Docker y host.docker.internal

El Compose de inteligencia usa:

```yaml
OLLAMA_BASE_URL: ${OLLAMA_BASE_URL:-http://host.docker.internal:11434}
extra_hosts:
  - "host.docker.internal:host-gateway"
```

Esto ayuda en Linux. En Docker Desktop, `host.docker.internal` suele funcionar directamente.

## Si Ollama no responde

El servicio mantiene fallbacks:

- Tags y resumen pueden responder sin modelo.
- Embeddings usan hash deterministico.

Pero esto es para ensenanza y degradacion; no reemplaza calidad semantica real.
