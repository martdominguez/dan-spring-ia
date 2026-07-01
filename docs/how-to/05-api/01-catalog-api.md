# 05.01 - Catalog API

Base URL local:

```text
http://localhost:8080
```

Swagger:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI:

```text
http://localhost:8080/v3/api-docs
```

## Paginacion y ordenamiento

Los listados usan `Page<T>` de Spring Data:

```text
?page=0&size=10&sort=title,asc
```

## Books

| Metodo | Endpoint | Descripcion |
|---|---|---|
| `GET` | `/api/books` | Lista paginada de libros. |
| `GET` | `/api/books/{id}` | Detalle de libro por id. |
| `GET` | `/api/books/search` | Busca por filtros. |
| `POST` | `/api/books` | Crea libro. |
| `PUT` | `/api/books/{id}` | Actualiza libro. |
| `DELETE` | `/api/books/{id}` | Borra libro. |

Filtros de search:

- `title`
- `author`
- `isbn`
- `category`
- `tag`

Ejemplo:

```bash
curl "http://localhost:8080/api/books/search?title=spring&page=0&size=10&sort=title,asc"
```

Payload de creacion simplificado:

```json
{
  "isbn13": "9780134685991",
  "title": "Effective Java",
  "subtitle": "Best Practices for the Java Platform",
  "publicationDate": "2018-01-06",
  "language": "English",
  "pageCount": 416,
  "publisherId": 1,
  "authorIds": [1],
  "categoryIds": [1],
  "tagIds": [1],
  "personalRating": 5,
  "readingStatus": "COMPLETED",
  "physicalBook": true,
  "favorite": true
}
```

## Authors

| Metodo | Endpoint |
|---|---|
| `GET` | `/api/authors` |
| `GET` | `/api/authors/{id}` |
| `POST` | `/api/authors` |
| `PUT` | `/api/authors/{id}` |
| `DELETE` | `/api/authors/{id}` |

## Publishers

| Metodo | Endpoint |
|---|---|
| `GET` | `/api/publishers` |
| `GET` | `/api/publishers/{id}` |
| `POST` | `/api/publishers` |
| `PUT` | `/api/publishers/{id}` |
| `DELETE` | `/api/publishers/{id}` |

## Categories

| Metodo | Endpoint |
|---|---|
| `GET` | `/api/categories` |
| `GET` | `/api/categories/{id}` |
| `POST` | `/api/categories` |
| `PUT` | `/api/categories/{id}` |
| `DELETE` | `/api/categories/{id}` |

## Tags

| Metodo | Endpoint |
|---|---|
| `GET` | `/api/tags` |
| `GET` | `/api/tags/{id}` |
| `POST` | `/api/tags` |
| `PUT` | `/api/tags/{id}` |
| `DELETE` | `/api/tags/{id}` |

## Errores

El servicio devuelve `ProblemDetail`:

- `400 Validation error`
- `404 Resource not found`
- `409 Data integrity conflict`

## Endpoints pendientes

- `GET /api/books/isbn/{isbn}` no existe actualmente, aunque `book-intelligence-service` intenta consumirlo. Siguiente mejora: implementarlo o cambiar inteligencia para usar `/api/books/search?isbn=...`.
