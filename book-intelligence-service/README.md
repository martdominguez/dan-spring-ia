# Book Intelligence Service

Second Spring Boot microservice for the educational book platform. `book-catalog-service` remains the source of truth for books; this service adds metadata extraction, ISBN enrichment, AI-assisted tagging and summaries, semantic search, recommendations, reading plans, and MCP tools.

## Platform Documentation

Complete Spanish documentation for the full three-project platform is available at:

- [`../docs/how-to/README.md`](../docs/how-to/README.md)
- [`../docs/how-to/03-services/02-book-intelligence-service.md`](../docs/how-to/03-services/02-book-intelligence-service.md)
- [`../docs/how-to/06-ai/01-spring-ai.md`](../docs/how-to/06-ai/01-spring-ai.md)
- [`../docs/how-to/06-ai/05-mcp.md`](../docs/how-to/06-ai/05-mcp.md)

Important current gap: `CatalogClient` needs alignment with the real catalog API. It currently expects flat arrays and an ISBN endpoint, while `book-catalog-service` exposes paginated responses and no `GET /api/books/isbn/{isbn}` endpoint yet.

## Stack

- Java 21, Spring Boot 3.5.x, Maven
- Spring Web, WebFlux `WebClient`, Actuator, Bean Validation
- Spring AI with Ollama by default and optional OpenAI-compatible configuration
- Spring AI MCP server support
- PDFBox for PDF extraction; EPUB metadata is read from the EPUB ZIP/OPF package
- JUnit 5, Mockito, WireMock-ready test dependency, Testcontainers dependency

## Architecture

Package layout follows a layered structure:

- `controller`: REST endpoints
- `service`: application workflows
- `metadata`: PDF and EPUB extraction strategies
- `integration.catalog`: REST client for `book-catalog-service`
- `integration.openlibrary` and `integration.googlebooks`: external enrichment clients
- `ai`: prompts, tagging, summaries, embeddings, recommendations
- `mcp`: selected tool surface for MCP clients
- `exception`: RFC 7807 Problem Details handling
- `config`: typed configuration and client setup

The service does not access the catalog database. It calls catalog REST APIs through `CatalogClient`.

## Configuration

Environment variables:

```bash
SERVER_PORT=8081
BOOK_CATALOG_SERVICE_URL=http://book-catalog-service:8080
OLLAMA_BASE_URL=http://host.docker.internal:11434
OLLAMA_CHAT_MODEL=qwen3:4b
OLLAMA_EMBEDDING_MODEL=nomic-embed-text
OPENAI_API_KEY=
AI_PROVIDER=ollama
MAX_UPLOAD_SIZE=20MB
SPRING_AUTOCONFIGURE_EXCLUDE=<default OpenAI auto-config exclusions>
```

OpenAI support is packaged but disabled by default so the app starts without an API key. To use OpenAI, provide `OPENAI_API_KEY`, disable Ollama if desired with `OLLAMA_ENABLED=false`, and override `SPRING_AUTOCONFIGURE_EXCLUDE` to an empty value or to the specific auto-config classes you still want excluded.

For local development outside Docker, use:

```bash
BOOK_CATALOG_SERVICE_URL=http://localhost:8080
OLLAMA_BASE_URL=http://localhost:11434
```

## REST API

- `GET /api/health`
- `POST /api/metadata/extract`
- `GET /api/enrichment/isbn/{isbn}`
- `POST /api/metadata/suggest`
- `POST /api/ai/tags`
- `POST /api/ai/summary`
- `POST /api/ai/semantic-search`
- `POST /api/ai/recommendations`
- `POST /api/ai/reading-plan`

Swagger UI is available at:

```text
http://localhost:8081/swagger-ui.html
```

## MCP Tools

The MCP tool bean exposes:

- `searchBooks`
- `findBookByIsbn`
- `recommendBooks`
- `generateReadingPlan`
- `suggestTags`
- `summarizeBookMetadata`

These call the same service layer as the REST API and only use books from `book-catalog-service` for search, recommendations, and reading plans.

## Running Locally

```bash
mvn spring-boot:run
```

Run tests:

```bash
mvn test
```

## Ollama

Install Ollama and pull local models, for example:

```bash
ollama pull qwen3:4b
ollama pull nomic-embed-text
```

When running in Docker, `OLLAMA_BASE_URL=http://host.docker.internal:11434` works on Docker Desktop. On Linux, the compose file includes `host-gateway`; adjust the URL if your Docker setup differs.

## Docker

Build the image:

```bash
docker build -t book-intelligence-service .
```

Run locally:

```bash
docker run -p 8081:8081 \
  -e BOOK_CATALOG_SERVICE_URL=http://host.docker.internal:8080 \
  -e OLLAMA_BASE_URL=http://host.docker.internal:11434 \
  -e AI_PROVIDER=ollama \
  book-intelligence-service
```

Run with Docker Compose:

```bash
docker compose up
```

The Dockerfile uses a multi-stage build. The Maven stage copies the wrapper and `pom.xml`, downloads dependencies first for better Docker layer caching, then copies `src` and runs tests during `mvn clean package`. The runtime stage copies only the executable Spring Boot JAR into a small Java 21 JRE image and runs as a non-root user. This is better than copying a locally built JAR because the image build is reproducible and CI-friendly.

## Semantic Search Tradeoff

The first version uses catalog data fetched at request time and computes similarities in memory. When a Spring AI embedding model is available, it uses that model. If not, it falls back to a deterministic hashed vector so the endpoint remains demonstrable. For larger catalogs, replace this with pgvector or another persistent vector store.

## Teaching Roadmap

1. Start with ISBN validation and metadata extraction.
2. Add external enrichment and result merging.
3. Introduce catalog-service integration through REST only.
4. Add AI prompts and structured JSON outputs.
5. Compare in-memory semantic search with pgvector.
6. Expose selected workflows through MCP.

## Future Improvements

- Persist embeddings and refresh them from catalog events.
- Add authenticated calls to `book-catalog-service`.
- Add richer EPUB parsing with a dedicated EPUB library.
- Add chapter-level extraction and summaries.
- Add contract tests against the real catalog service API.
