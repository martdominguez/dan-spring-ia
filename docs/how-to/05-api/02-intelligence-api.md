# 05.02 - Intelligence API

Base URL local:

```text
http://localhost:8081
```

Swagger:

```text
http://localhost:8081/swagger-ui.html
```

## Health

```bash
curl http://localhost:8081/api/health
```

Respuesta:

```json
{
  "status": "UP",
  "service": "book-intelligence-service"
}
```

## Metadata extraction

```http
POST /api/metadata/extract
Content-Type: multipart/form-data
```

Campo:

- `file`: PDF o EPUB.

Ejemplo:

```bash
curl -F "file=@book.pdf" http://localhost:8081/api/metadata/extract
```

Respuesta: `MetadataExtractionResponse` con titulo, autores, publisher, idioma, ISBN, paginas, formato, score y warnings.

## Metadata suggest

```http
POST /api/metadata/suggest
Content-Type: application/json
```

Payload:

```json
{
  "isbn": "9780134685991",
  "title": "Effective Java",
  "authors": ["Joshua Bloch"],
  "publisher": "Addison-Wesley",
  "description": "Java best practices",
  "categories": ["Programming"]
}
```

Devuelve metadata sugerida, posibles duplicados, score, warnings, categorias y tags.

## ISBN enrichment

```bash
curl http://localhost:8081/api/enrichment/isbn/9780134685991
```

Usa Open Library y Google Books.

## AI endpoints

### Tags

```http
POST /api/ai/tags
```

```json
{
  "title": "Spring Boot in Action",
  "description": "A Java book",
  "authors": ["Craig Walls"],
  "categories": ["Programming"],
  "extractedText": null
}
```

### Summary

```http
POST /api/ai/summary
```

```json
{
  "title": "Effective Java",
  "description": "Best practices for Java",
  "extractedText": null,
  "notes": null
}
```

### Semantic search

```http
POST /api/ai/semantic-search
```

```json
{
  "query": "beginner Java books"
}
```

### Recommendations

```http
POST /api/ai/recommendations
```

```json
{
  "prompt": "Recommend books about Spring"
}
```

### Reading plan

```http
POST /api/ai/reading-plan
```

```json
{
  "learningGoal": "I want to learn Kubernetes",
  "availableTime": "4 weeks",
  "currentKnowledgeLevel": "beginner",
  "preferredCategories": ["DevOps"]
}
```

## Errores

`GlobalExceptionHandler` devuelve `ProblemDetail` para:

- errores de dominio (`BookIntelligenceException`)
- validaciones
- archivo demasiado grande
- downstream no disponible

## Implementacion parcial

Los endpoints semanticos dependen de `CatalogClient`. El contrato actual del cliente no coincide con la respuesta paginada de `book-catalog-service`. Ver [servicio de inteligencia](../03-services/02-book-intelligence-service.md).
