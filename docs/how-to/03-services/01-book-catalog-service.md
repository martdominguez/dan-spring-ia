# 03.01 - book-catalog-service

## Proposito

`book-catalog-service` es el microservicio fuente de verdad para los datos del catalogo. Toda creacion, modificacion y borrado persistente de libros, autores, editoriales, categorias y tags debe pasar por este servicio.

No contiene IA, embeddings, MCP ni llamadas a modelos. Esa separacion es deliberada.

## Stack verificado

- Java 21
- Spring Boot `3.5.0`
- Spring Web
- Spring Data JPA
- Bean Validation
- PostgreSQL
- Flyway
- Springdoc OpenAPI `2.8.8`
- MapStruct `1.6.3`
- Lombok
- Actuator
- JUnit 5
- Testcontainers PostgreSQL

## Estructura de paquetes

| Paquete | Funcion |
|---|---|
| `controller` | Endpoints REST y anotaciones OpenAPI. |
| `dto` | Contratos de request/response. |
| `entity` | Modelo JPA persistente. |
| `repository` | Repositorios Spring Data JPA. |
| `service` | Casos de uso, validacion de relaciones y reglas de negocio. |
| `mapper` | MapStruct entre entidades y DTOs. |
| `specification` | Filtros combinables para busqueda de libros. |
| `exception` | Manejo global con `ProblemDetail`. |
| `config` | OpenAPI y serializacion estable de `Page`. |

## Modelo de dominio

Entidades principales:

- `Book`
- `Author`
- `Publisher`
- `Category`
- `Tag`

Enum:

- `ReadingStatus`: `NOT_STARTED`, `READING`, `COMPLETED`, `ABANDONED`

Relaciones:

- `Book` -> `Publisher`: muchos libros pueden referenciar una editorial.
- `Book` <-> `Author`: many-to-many via `book_authors`.
- `Book` <-> `Category`: many-to-many via `book_categories`.
- `Book` <-> `Tag`: many-to-many via `book_tags`.

## Esquema de base

Flyway crea el esquema en `src/main/resources/db/migration/V1__create_catalog_schema.sql`.

Tablas:

- `books`
- `authors`
- `publishers`
- `categories`
- `tags`
- `book_authors`
- `book_categories`
- `book_tags`

Restricciones importantes:

- `isbn10` unico, longitud 10.
- `isbn13` unico, longitud 13.
- `personal_rating` entre 1 y 5.
- `page_count` positivo.
- `purchase_price` positivo.
- nombres unicos en editoriales, categorias y tags.
- nombre y apellido de autor unicos como par.

## DTOs y validaciones

`BookRequest` valida:

- `title` obligatorio.
- `pageCount` positivo.
- `personalRating` entre 1 y 5.
- `purchasePrice` positivo.
- ISBN-10 de 10 caracteres si se informa.
- ISBN-13 de 13 caracteres si se informa.
- fechas de publicacion y compra no futuras.

`AuthorRequest` valida:

- `firstName` obligatorio.
- `lastName` obligatorio.
- `deathDate` posterior a `birthDate` si ambas existen.

`PublisherRequest` valida:

- `name` obligatorio.
- `website` como URL si se informa.

`CategoryRequest` y `TagRequest` requieren `name`.

## API REST

Base URL local: `http://localhost:8080`

| Recurso | Endpoints |
|---|---|
| Books | `GET /api/books`, `POST /api/books`, `GET /api/books/{id}`, `PUT /api/books/{id}`, `DELETE /api/books/{id}` |
| Search | `GET /api/books/search?title=&author=&isbn=&category=&tag=` |
| Authors | `GET /api/authors`, `POST /api/authors`, `GET /api/authors/{id}`, `PUT /api/authors/{id}`, `DELETE /api/authors/{id}` |
| Publishers | `GET /api/publishers`, `POST /api/publishers`, `GET /api/publishers/{id}`, `PUT /api/publishers/{id}`, `DELETE /api/publishers/{id}` |
| Categories | `GET /api/categories`, `POST /api/categories`, `GET /api/categories/{id}`, `PUT /api/categories/{id}`, `DELETE /api/categories/{id}` |
| Tags | `GET /api/tags`, `POST /api/tags`, `GET /api/tags/{id}`, `PUT /api/tags/{id}`, `DELETE /api/tags/{id}` |

Todos los listados devuelven `Page<T>` y aceptan `page`, `size`, `sort`.

## Manejo de errores

`GlobalExceptionHandler` devuelve `ProblemDetail`:

- `404` para `ResourceNotFoundException`.
- `400` para validaciones.
- `409` para conflictos de integridad de datos.

## Swagger/OpenAPI

```text
http://localhost:8080/swagger-ui.html
http://localhost:8080/v3/api-docs
```

## Configuracion

`application.yml`:

| Variable | Default |
|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/book_catalog` |
| `SPRING_DATASOURCE_USERNAME` | `book_catalog` |
| `SPRING_DATASOURCE_PASSWORD` | `book_catalog` |
| `SERVER_PORT` | `8080` |

## Ejecutar localmente

```bash
cd book-catalog-service
docker compose up -d postgres
./mvnw spring-boot:run
```

## Ejecutar con Docker Compose

```bash
cd book-catalog-service
docker compose up --build
```

Servicios Compose:

- `postgres` en `5432`
- `book-catalog-service` en `8080`
- volumen `book_catalog_postgres_data`
- red `book-catalog-network`

## Dockerfile

Multi-stage:

1. `maven:3.9.10-eclipse-temurin-21` compila y empaqueta.
2. `eclipse-temurin:21-jre-alpine` ejecuta el JAR como usuario no root `spring`.

## Tests

```bash
cd book-catalog-service
./mvnw test
```

Tests reales:

- `BookControllerTest`: `@WebMvcTest`, MockMvc y servicio mockeado.
- `BookServiceTest`: Mockito para reglas de servicio.
- `BookRepositoryTest`: Testcontainers con PostgreSQL 16.
- `AbstractPostgresTest`: configura contenedor PostgreSQL y perfil `test`.

## Mejoras sugeridas

- Agregar `GET /api/books/isbn/{isbn}` porque `book-intelligence-service` lo intenta consumir.
- Agregar endpoint especializado para inteligencia que devuelva una lista plana o adaptar `CatalogClient` para leer paginas.
- Agregar seguridad/autenticacion.
- Agregar datos seed para laboratorios.
