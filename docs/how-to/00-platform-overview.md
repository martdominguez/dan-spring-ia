# 00 - Vision general de la plataforma

Book Library es una plataforma educativa para administrar una biblioteca personal y experimentar con integraciones de IA sin mezclar responsabilidades. La plataforma tiene tres proyectos:

| Proyecto | Puerto por defecto | Responsabilidad |
|---|---:|---|
| `book-catalog-service` | `8080` | CRUD de libros, autores, editoriales, categorias y tags. Es la fuente de verdad del catalogo. |
| `book-intelligence-service` | `8081` | Extraccion de metadata, enriquecimiento por ISBN, sugerencias IA, busqueda semantica, recomendaciones, reading plans y tools MCP. No posee la base de datos del catalogo. |
| `frontend` | `3000` | Interfaz Next.js para CRUD tradicional, importacion asistida, acciones IA revisadas por usuario y asistente conversacional con AI SDK. |

## Que hace

- Permite gestionar un catalogo personal de libros.
- Expone APIs REST documentadas con Swagger en los backends Spring Boot.
- Usa PostgreSQL para persistir el catalogo.
- Usa Flyway para crear el esquema del catalogo.
- Extrae metadata de archivos PDF y EPUB.
- Detecta y valida ISBN.
- Enriquece metadata desde Open Library y Google Books.
- Genera tags y resumenes usando Spring AI cuando hay modelo disponible, con fallback educativo cuando no lo hay.
- Realiza busqueda semantica y recomendaciones a partir del catalogo.
- Expone herramientas MCP desde `book-intelligence-service`.
- Ofrece un chat con AI SDK en el frontend, con streaming y tool calling.

## Por que tres proyectos

La separacion es intencional:

- El catalogo conserva reglas de negocio deterministicas y persistencia.
- La inteligencia produce sugerencias y consultas semanticas sin escribir directamente en el catalogo.
- El frontend coordina experiencia de usuario y obliga a revisar cualquier dato generado por IA antes de guardar.

Esto permite explicar en clase microservicios, contratos REST, persistencia, IA asistida y UX de revision sin convertir todo en una sola aplicacion monolitica.

## Diagrama de alto nivel

```mermaid
flowchart TD
    UI[Next.js Frontend :3000] -->|CRUD REST| CAT[book-catalog-service :8080]
    UI -->|IA REST| INT[book-intelligence-service :8081]
    UI -->|AI SDK /api/chat| CHAT[Route Handler app/api/chat]
    CHAT -->|tools REST| INT

    INT -->|REST| CAT
    INT -->|Spring AI| OLLAMA[Ollama / modelo local]
    INT -->|opcional| OPENAI[OpenAI]
    INT --> OL[Open Library]
    INT --> GB[Google Books]

    CAT --> DB[(PostgreSQL :5432)]
```

## Funcionalidades CRUD tradicionales

Viven en `book-catalog-service` y se consumen desde el frontend:

- Libros
- Autores
- Editoriales
- Categorias
- Tags
- Paginacion, ordenamiento y busqueda de libros por filtros
- Validaciones de datos
- Manejo de errores RFC 7807 con `ProblemDetail`

## Funcionalidades con IA o inteligencia

Viven en `book-intelligence-service` o en el chat AI SDK del frontend:

- Extraccion de metadata PDF/EPUB.
- Enriquecimiento por ISBN.
- Sugerencias de tags.
- Generacion de resumen.
- Busqueda semantica.
- Recomendaciones.
- Reading plan.
- Tools MCP.
- Chat con AI SDK y tool calling.

## Preparado para MCP y clientes externos de IA

`book-intelligence-service` incluye `spring-ai-starter-mcp-server-webmvc` y registra tools con `MethodToolCallbackProvider`. Las tools reales estan en `BookIntelligenceTools`:

- `searchBooks`
- `findBookByIsbn`
- `recommendBooks`
- `generateReadingPlan`
- `suggestTags`
- `summarizeBookMetadata`

## Brechas reales detectadas

- `CatalogClient` de `book-intelligence-service` espera arrays desde `/api/books`, pero `book-catalog-service` devuelve `Page<BookResponse>`. Esto puede afectar busqueda semantica, recomendaciones y reading plans. **Siguiente mejora sugerida:** adaptar el cliente para leer `content` de la pagina o agregar endpoints especificos para inteligencia.
- `CatalogClient.findByIsbn()` llama `/api/books/isbn/{isbn}`, pero ese endpoint no existe en `BookController`. **Pendiente:** agregar endpoint ISBN en catalogo o cambiar la llamada a `/api/books/search?isbn=...`.
- El frontend no tiene suite de tests automatizada todavia. **Pendiente:** agregar tests unitarios/componentes y e2e.
