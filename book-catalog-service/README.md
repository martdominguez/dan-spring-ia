# Book Catalog Service

A Spring Boot microservice for managing the catalog of a personal library. This is intentionally limited to catalog domain behavior: it does not include AI, LLM calls, semantic search, MCP, messaging, or security in this first iteration.

## Platform Documentation

Complete Spanish documentation for the full three-project platform is available at:

- [`../docs/how-to/README.md`](../docs/how-to/README.md)
- [`../docs/how-to/03-services/01-book-catalog-service.md`](../docs/how-to/03-services/01-book-catalog-service.md)
- [`../docs/how-to/05-api/01-catalog-api.md`](../docs/how-to/05-api/01-catalog-api.md)

Important current gap: `book-intelligence-service` currently expects an ISBN endpoint and flat catalog responses for some intelligence workflows. This catalog service exposes paginated endpoints and does not yet expose `GET /api/books/isbn/{isbn}`. See the integrated documentation for details.

## Architecture

The project uses a layered structure that is easy to explain in class while still following Clean Architecture and DDD-inspired boundaries:

- `controller`: REST API endpoints and OpenAPI annotations.
- `dto`: request and response contracts. JPA entities are never exposed directly.
- `entity`: catalog domain persistence model.
- `repository`: Spring Data JPA repositories.
- `service`: business use cases and relationship validation.
- `mapper`: MapStruct DTO mapping.
- `specification`: composable book search filters.
- `exception`: global RFC 7807 Problem Details handling.
- `config`: application-level configuration.

## Technology Stack

- Java 21
- Spring Boot 3.5.x
- Maven
- Spring Web
- Spring Data JPA
- PostgreSQL
- Flyway
- Bean Validation
- Spring Boot Actuator
- Springdoc OpenAPI
- MapStruct
- Lombok
- JUnit 5
- Testcontainers
- Docker and Docker Compose

## Domain

The catalog manages books, authors, publishers, categories, and tags. A book supports ISBN-10 and ISBN-13, publication metadata, personal ownership details, reading status, boolean flags, and audit timestamps.

Reading statuses:

- `NOT_STARTED`
- `READING`
- `COMPLETED`
- `ABANDONED`

## REST API

Base endpoints:

- `GET /api/books`
- `POST /api/books`
- `GET /api/books/{id}`
- `PUT /api/books/{id}`
- `DELETE /api/books/{id}`
- `GET /api/books/search?title=spring&author=bloch&isbn=978&category=cloud&tag=kubernetes`
- `GET|POST|PUT|DELETE /api/authors`
- `GET|POST|PUT|DELETE /api/publishers`
- `GET|POST|PUT|DELETE /api/categories`
- `GET|POST|PUT|DELETE /api/tags`

All list and search endpoints support Spring pagination and sorting parameters such as `page`, `size`, and `sort`.

## Run Locally

Start PostgreSQL locally, then run:

```bash
./mvnw spring-boot:run
```

Default connection settings are:

```text
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/book_catalog
SPRING_DATASOURCE_USERNAME=book_catalog
SPRING_DATASOURCE_PASSWORD=book_catalog
```

Flyway creates the schema automatically on startup.

## Swagger

After starting the service, open:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON is available at:

```text
http://localhost:8080/v3/api-docs
```

## Tests

Run all tests:

```bash
./mvnw test
```

Repository tests use PostgreSQL through Testcontainers. If Docker is unavailable, those container-backed tests are skipped by the Testcontainers JUnit integration.

## Docker Build

Build the application image:

```bash
docker build -t book-catalog-service .
```

The `Dockerfile` uses a multi-stage build:

1. The build stage uses a Maven image with Java 21. It copies the Maven wrapper and `pom.xml`, downloads dependencies, copies the source tree, runs tests, and produces the executable Spring Boot JAR.
2. The runtime stage uses a lightweight Java 21 JRE image. It copies only the executable JAR, exposes port `8080`, and runs as a non-root user.

This is preferable to copying a locally built JAR because the image is reproducible: the Docker build contains the full compile and test process. The final image does not contain Maven, source files, test classes, or build cache.

Docker layer caching is used by copying `pom.xml` and the Maven wrapper before the full source tree. Dependency download happens in an earlier layer, so source-only changes usually reuse the dependency layer and rebuild faster.

## Docker Compose

Run the service and PostgreSQL together:

```bash
docker compose up
```

Compose provides:

- `book-catalog-service`
- PostgreSQL 16
- persistent PostgreSQL volume
- health checks
- startup ordering based on PostgreSQL readiness
- shared bridge network
- restart policies

## Build Package

Create the executable JAR locally:

```bash
./mvnw clean package
```

## Design Decisions

- DTOs are separate from entities to keep persistence concerns out of the API contract.
- Book write requests use relationship IDs. This keeps client payloads simple and makes missing references explicit.
- Search uses Spring Data Specifications so filters can be combined without custom query explosion.
- Database constraints mirror application validation for important invariants such as ISBN length, rating range, and positive numeric values.
- Spring Security is intentionally absent in this iteration to keep the catalog service focused.

## Future Roadmap

- Add authentication and authorization in a later iteration.
- Add richer duplicate detection for ISBN and title combinations.
- Add import/export workflows.
- Add a separate AI metadata and recommendation microservice.
- Add integration with an API gateway and service discovery if the larger application needs them.
