# 05.03 - Frontend routes

Base URL local:

```text
http://localhost:3000
```

## Rutas de paginas

| Ruta | Tipo | Descripcion |
|---|---|---|
| `/` | redirect | Redirige a `/dashboard`. |
| `/dashboard` | Server Component dinamico | Conteos de libros, autores, editoriales, categorias y tags. |
| `/books` | Server Component dinamico | Lista, filtra, ordena y elimina libros. |
| `/books/new` | Server Component + Client Form | Crea libro y carga datos de referencia. |
| `/books/[id]` | Server Component dinamico | Detalle de libro. |
| `/books/[id]/edit` | Server Component + Client Form | Edita libro. |
| `/authors` | Server Component + Client Manager | CRUD autores. |
| `/publishers` | Server Component + Client Manager | CRUD editoriales. |
| `/categories` | Server Component + Client Manager | CRUD categorias. |
| `/tags` | Server Component + Client Manager | CRUD tags. |
| `/import` | Server Component + Client Wizard | Importacion PDF/EPUB asistida. |
| `/assistant` | Client Chat | Chat AI SDK con streaming y tools. |
| `/settings` | Static | Muestra URLs configuradas. |

## Route handlers

| Metodo | Ruta | Descripcion |
|---|---|---|
| `POST` | `/api/chat` | AI SDK chat route con `streamText()` y tools. |

## Server Actions

Catalogo:

- `app/actions/catalog-actions.js`

Inteligencia:

- `app/actions/intelligence-actions.js`

## Archivos de API frontend

- `lib/catalog-api.js`: llama a `book-catalog-service`.
- `lib/intelligence-api.js`: llama a `book-intelligence-service`.
- `lib/ai/chat-tools.js`: define tools AI SDK que llaman a inteligencia.

## Estados de UI

- `app/loading.js`: skeleton simple.
- `app/error.js`: error boundary con retry.
- `app/not-found.js`: 404.
- `DeleteButton`: eliminacion optimista.
- `AssistantWorkspace`: streaming, stop, markdown, tool visualization.

## Pendiente

- No hay tests frontend automatizados.
- No hay persistencia de historial de chat; el historial vive en estado cliente durante la sesion.
