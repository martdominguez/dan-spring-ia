# 03.02 - book-intelligence-service

## Proposito

`book-intelligence-service` agrega capacidades de IA e inteligencia alrededor del catalogo, pero no es dueno de los datos persistentes. Consulta `book-catalog-service` por REST y devuelve sugerencias, resultados semanticos o metadata enriquecida.

## Stack verificado

- Java 21
- Spring Boot `3.5.8`
- Spring Web y WebFlux `WebClient`
- Spring AI `1.0.3`
- Ollama starter
- OpenAI starter empaquetado pero deshabilitado por defecto
- Spring AI MCP Server WebMVC
- PDFBox `3.0.5`
- Springdoc OpenAPI `2.8.9`
- WireMock dependency para tests futuros
- Testcontainers dependency

## Estructura

| Paquete | Funcion |
|---|---|
| `controller` | Endpoints REST: metadata, enrichment, AI y health. |
| `service` | Workflows de extraccion, sugerencia, busqueda semantica. |
| `metadata` | Estrategias para PDF y EPUB. |
| `integration.catalog` | Cliente REST hacia `book-catalog-service`. |
| `integration.openlibrary` | Cliente Open Library. |
| `integration.googlebooks` | Cliente Google Books. |
| `ai` | Chat estructurado, embeddings, tags, resumenes, recomendaciones. |
| `mcp` | Tools MCP expuestas con Spring AI. |
| `exception` | `ProblemDetail` para errores del dominio, validacion y downstream. |
| `config` | Propiedades tipadas, `WebClient`, MCP. |

## API REST

Base URL local: `http://localhost:8081`

| Metodo | Endpoint | Funcion |
|---|---|---|
| `GET` | `/api/health` | Health propio simple. |
| `POST` | `/api/metadata/extract` | Sube `multipart/form-data` con `file` PDF/EPUB. |
| `POST` | `/api/metadata/suggest` | Sugiere metadata, posibles duplicados, categorias y tags. |
| `GET` | `/api/enrichment/isbn/{isbn}` | Enriquece por ISBN desde Open Library y Google Books. |
| `POST` | `/api/ai/tags` | Sugiere tags normalizados. |
| `POST` | `/api/ai/summary` | Genera resumen y topicos. |
| `POST` | `/api/ai/semantic-search` | Busca libros semanticamente. |
| `POST` | `/api/ai/recommendations` | Recomienda libros desde el catalogo. |
| `POST` | `/api/ai/reading-plan` | Genera plan de lectura. |

Swagger:

```text
http://localhost:8081/swagger-ui.html
```

## Integracion con catalogo

`CatalogClient` usa `WebClient` con `BOOK_CATALOG_SERVICE_URL`.

Uso previsto:

- Buscar posibles duplicados.
- Obtener libros para busqueda semantica.
- Encontrar libro por ISBN.

Implementacion real a revisar:

- `searchBooks()` llama `/api/books?q=...`, pero el catalogo no implementa parametro `q`.
- `getAllBooksForIntelligence()` espera `CatalogBook[]`, pero `/api/books` devuelve `Page<BookResponse>`.
- `findByIsbn()` llama `/api/books/isbn/{isbn}`, endpoint pendiente en catalogo.

Estas brechas no invalidan la arquitectura, pero son tareas necesarias para que recomendaciones/semantica trabajen contra el catalogo real sin adaptadores.

## Extraccion de metadata

PDF:

- Clase `PdfMetadataExtractor`.
- Usa PDFBox.
- Lee metadata del documento y primeras paginas.
- Busca ISBN con `IsbnUtils.findFirstValid`.
- Devuelve titulo, autores, productor como publisher, paginas, formato `PDF`, score y warnings.

EPUB:

- Clase `EpubMetadataExtractor`.
- Lee el ZIP y busca `.opf`.
- Extrae `dc:title`, `dc:creator`, `dc:publisher`, `dc:language`, `dc:identifier`.
- Busca ISBN en metadata y nombre de archivo.

## ISBN

`IsbnUtils`:

- Normaliza quitando separadores.
- Valida ISBN-10 con checksum, incluyendo `X`.
- Valida ISBN-13 con checksum.
- Busca el primer ISBN valido en texto.

## Enriquecimiento por ISBN

`EnrichmentService` combina:

- `OpenLibraryClient`
- `GoogleBooksClient`

Devuelve `EnrichedBookMetadata` con titulo, subtitulo, autores, editorial, fecha, idioma, paginas, descripcion, categorias, portada, fuente y score.

## Spring AI

`StructuredAiClient` usa `ObjectProvider<ChatClient.Builder>`. Si no hay builder o falla el modelo, devuelve `Optional.empty()` y los servicios aplican fallback.

Servicios IA:

- `TagGenerationService`: prompt JSON para tags; fallback por titulo/categorias.
- `SummaryGenerationService`: prompt JSON para resumen; fallback con descripcion.
- `EmbeddingService`: usa `EmbeddingModel` si existe; fallback hash de 128 dimensiones.
- `SemanticSearchService`: calcula similitud coseno en memoria.
- `RecommendationService`: recomienda desde resultados semanticos y genera reading plans simples.

## Ollama y OpenAI

Defaults:

- `AI_PROVIDER=ollama`
- `OLLAMA_BASE_URL=http://host.docker.internal:11434`
- `OLLAMA_CHAT_MODEL=qwen3:4b`
- `OLLAMA_EMBEDDING_MODEL=nomic-embed-text`
- `OPENAI_ENABLED=false`

OpenAI esta empaquetado, pero las autoconfiguraciones OpenAI se excluyen por default via `SPRING_AUTOCONFIGURE_EXCLUDE`. Para usar OpenAI hay que proveer `OPENAI_API_KEY`, activar `OPENAI_ENABLED=true` y ajustar exclusiones.

## MCP

`McpToolConfig` registra `BookIntelligenceTools` con `MethodToolCallbackProvider`.

Tools:

- `searchBooks`
- `findBookByIsbn`
- `recommendBooks`
- `generateReadingPlan`
- `suggestTags`
- `summarizeBookMetadata`

## Ejecutar local

```bash
cd book-intelligence-service
BOOK_CATALOG_SERVICE_URL=http://localhost:8080 \
OLLAMA_BASE_URL=http://localhost:11434 \
./mvnw spring-boot:run
```

## Docker

```bash
cd book-intelligence-service
docker compose up --build
```

Compose expone:

- `book-intelligence-service` en `8081`
- `host.docker.internal:host-gateway` para Linux/Docker

## Tests

```bash
cd book-intelligence-service
./mvnw test
```

Tests actuales:

- `HealthControllerTest`
- `IsbnUtilsTest`
- `TagGenerationServiceTest`
- `SemanticSearchServiceTest`

## Mejoras sugeridas

- Corregir contrato `CatalogClient` vs `book-catalog-service`.
- Agregar contract tests contra API real del catalogo.
- Persistir embeddings o usar pgvector/vector store para catalogos grandes.
- Mejorar parsing EPUB con libreria dedicada.
- Agregar tests de clientes externos con WireMock.
