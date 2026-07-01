# Endpoints REST

## Objetivo

Mapear los endpoints publicados por `book-intelligence-service` y su proposito.

## Explicacion conceptual

Una API REST organiza capacidades como recursos y operaciones HTTP. En este servicio, los endpoints no representan entidades persistidas propias, sino workflows: extraer metadata, enriquecer por ISBN, sugerir tags, resumir, buscar semanticamente y crear planes.

## Como se aplica en este proyecto

Endpoints actuales:

| Metodo | Ruta | Uso |
| --- | --- | --- |
| `GET` | `/api/health` | Health simple. |
| `POST` | `/api/metadata/extract` | Upload PDF/EPUB multipart. |
| `POST` | `/api/metadata/suggest` | Sugerir metadata, duplicados y tags. |
| `GET` | `/api/enrichment/isbn/{isbn}` | Enriquecer por ISBN. |
| `POST` | `/api/ai/tags` | Generar tags. |
| `POST` | `/api/ai/summary` | Generar resumen. |
| `POST` | `/api/ai/semantic-search` | Buscar libros por significado. |
| `POST` | `/api/ai/recommendations` | Recomendar libros del catalogo. |
| `POST` | `/api/ai/reading-plan` | Crear plan de lectura. |

## Diagrama

```mermaid
flowchart TD
    REST[REST Controllers] --> META[MetadataController]
    REST --> ENRICH[EnrichmentController]
    REST --> AI[AiController]
    META --> SVC[Service layer]
    ENRICH --> SVC
    AI --> SVC
```

## Buenas practicas

- Usar `POST` para workflows con cuerpo complejo.
- Mantener rutas orientadas a capacidades claras.
- Documentar request/response con OpenAPI.
- No exponer entidades internas.

## Errores comunes

- Poner logica de negocio en controladores.
- Devolver mapas genericos en toda la API.
- Usar `GET` para operaciones con cuerpo o efectos complejos.

## Preguntas de repaso

1. Que endpoints dependen del catalogo?
2. Que endpoint consume multipart?
3. Que endpoints pueden depender de un modelo de IA?

## Ejercicios sugeridos

1. Probar todos los endpoints desde Swagger UI.
2. Escribir ejemplos `curl` para metadata y tags.
