# 01 - Primeros pasos

## Requisitos

| Herramienta | Uso |
|---|---|
| Java 21 | Backends Spring Boot. |
| Maven o Maven Wrapper | Compilar y testear servicios. |
| Docker | PostgreSQL, builds y Testcontainers. |
| Node.js 22+ | Frontend Next.js y AI SDK v7. |
| npm | Dependencias frontend. |
| Ollama | Opcional para IA local. |
| OpenAI API key | Necesaria para el chat AI SDK del frontend si se usa `@ai-sdk/openai`. |

## Clonar y ubicarse en el repo

```bash
cd /home/martdominguez/Documentos/devs/utn/dan-spring-ia
```

## Orden recomendado para levantar la plataforma

1. Iniciar PostgreSQL y `book-catalog-service`.
2. Iniciar `book-intelligence-service`.
3. Iniciar `frontend`.
4. Abrir Swagger y la UI.

## Catalogo local

Desde `book-catalog-service`:

```bash
docker compose up -d postgres
./mvnw spring-boot:run
```

URLs:

- API: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`
- Actuator health: `http://localhost:8080/actuator/health`

## Inteligencia local

Desde `book-intelligence-service`:

```bash
BOOK_CATALOG_SERVICE_URL=http://localhost:8080 \
OLLAMA_BASE_URL=http://localhost:11434 \
./mvnw spring-boot:run
```

URLs:

- API: `http://localhost:8081`
- Swagger: `http://localhost:8081/swagger-ui.html`
- Health propio: `http://localhost:8081/api/health`

## Frontend local

Desde `frontend`:

```bash
cp .env.example .env.local
npm install
npm run dev
```

Variables minimas en `.env.local`:

```bash
NEXT_PUBLIC_CATALOG_API=http://localhost:8080
NEXT_PUBLIC_INTELLIGENCE_API=http://localhost:8081
OPENAI_API_KEY=
AI_ASSISTANT_MODEL=gpt-4.1-mini
```

URL:

- Frontend: `http://localhost:3000`

## Ollama opcional

Para usar modelos locales con `book-intelligence-service`:

```bash
ollama pull qwen3:4b
ollama pull nomic-embed-text
ollama serve
```

Si no hay modelo disponible, algunas funcionalidades tienen fallback:

- Tags: fallback basado en titulo/categorias.
- Resumen: fallback con descripcion o mensaje de no disponibilidad.
- Embeddings: fallback vectorial deterministico por hash.

## Chat AI SDK

El chat del frontend usa `@ai-sdk/openai`. Para que responda, configurar:

```bash
OPENAI_API_KEY=sk-...
AI_ASSISTANT_MODEL=gpt-4.1-mini
```

El LLM no consulta la base ni el catalogo directamente. Solo puede invocar tools del frontend que llaman a `book-intelligence-service`.
