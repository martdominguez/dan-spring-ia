# 07.02 - Backend tests

## book-catalog-service

Ejecutar:

```bash
cd book-catalog-service
./mvnw test
```

Tests existentes:

| Test | Tipo | Que valida |
|---|---|---|
| `BookControllerTest` | `@WebMvcTest` | Search, validacion de titulo, 404 con `ProblemDetail`. |
| `BookServiceTest` | Mockito | Defaults y errores de servicio. |
| `BookRepositoryTest` | Integracion con PostgreSQL | Specifications combinadas. |
| `AbstractPostgresTest` | Base test | Testcontainers PostgreSQL 16 con perfil `test`. |

Testcontainers:

```java
@Testcontainers(disabledWithoutDocker = true)
```

Si Docker no esta disponible, los tests dependientes de contenedor pueden omitirse por integracion JUnit/Testcontainers.

## book-intelligence-service

Ejecutar:

```bash
cd book-intelligence-service
./mvnw test
```

Tests existentes:

| Test | Tipo | Que valida |
|---|---|---|
| `HealthControllerTest` | `@WebMvcTest` | `GET /api/health`. |
| `IsbnUtilsTest` | Unit | Normalizacion, validacion ISBN-10/13, deteccion en texto. |
| `TagGenerationServiceTest` | Unit con mocks | Fallback cuando no hay `ChatClient`. |
| `SemanticSearchServiceTest` | Unit con mocks | Ranking con embeddings fallback. |

## Pendientes recomendados

- Tests de `MetadataController` con PDF/EPUB pequenos.
- Tests de `EnrichmentService` con WireMock para Open Library/Google Books.
- Contract tests para `CatalogClient` contra `book-catalog-service`.
- Tests MCP de tools.
- Tests para errores downstream.
