# 03.03 - Next.js frontend

## Proposito

El frontend ofrece una interfaz web para:

- CRUD tradicional del catalogo.
- Importacion asistida por IA.
- Acciones IA dentro del formulario de libro.
- Chat conversacional con AI SDK, streaming y tool calling.

## Stack verificado

- Next.js `16.2.9`
- React `19.2.4`
- JavaScript
- Tailwind CSS 4
- shadcn/ui-style local components
- Lucide Icons
- React Hook Form
- Zod
- AI SDK `ai@7.0.9`
- `@ai-sdk/openai`
- `@ai-sdk/react`
- `react-markdown`
- `remark-gfm`
- Node `>=22`

## Estructura App Router

Rutas principales:

- `/dashboard`
- `/books`
- `/books/new`
- `/books/[id]`
- `/books/[id]/edit`
- `/authors`
- `/publishers`
- `/categories`
- `/tags`
- `/import`
- `/assistant`
- `/settings`
- `/api/chat`

## Layout

`components/layout/app-shell.jsx` implementa:

- sidebar desktop
- drawer mobile
- top bar
- main content
- footer

## Comunicacion con backends

Catalogo:

- `lib/catalog-api.js`
- Base URL: `NEXT_PUBLIC_CATALOG_API`
- Usado por Server Components y `catalog-actions.js`.

Inteligencia:

- `lib/intelligence-api.js`
- Base URL: `NEXT_PUBLIC_INTELLIGENCE_API`
- Usado por `intelligence-actions.js` y AI SDK tools.

Chat AI SDK:

- `app/api/chat/route.js`
- Usa `streamText()`
- Modelo: `AI_ASSISTANT_MODEL` o `gpt-4.1-mini`
- Provider: `@ai-sdk/openai`
- Requiere `OPENAI_API_KEY`

## Server Components

Las lecturas de datos se hacen en Server Components cuando es posible:

- `/dashboard`
- `/books`
- `/books/[id]`
- `/books/new`
- `/books/[id]/edit`
- `/authors`
- `/publishers`
- `/categories`
- `/tags`
- `/import`

Las paginas que dependen de APIs runtime usan `export const dynamic = "force-dynamic"`.

## Client Components

Se usan cuando hay estado del navegador:

- `BookForm`
- `EntityManager`
- `ImportWizard`
- `AssistantWorkspace`
- `BookAiAssist`
- `DeleteButton`

## Server Actions

Catalogo:

- `saveBookAction`
- `deleteBookAction`
- `saveAuthorAction`
- `deleteAuthorAction`
- `savePublisherAction`
- `deletePublisherAction`
- `saveCategoryAction`
- `deleteCategoryAction`
- `saveTagAction`
- `deleteTagAction`

Inteligencia:

- `extractMetadataAction`
- `enrichByIsbnAction`
- `mergeEnrichmentAction`
- `suggestTagsAction`
- `generateSummaryAction`
- `detectDuplicatesAction`
- `semanticSearchAction`
- `recommendationsAction`

## Pantallas CRUD

CRUD completo para:

- Books
- Authors
- Publishers
- Categories
- Tags

Soporta:

- Paginacion
- Ordenamiento
- Filtrado simple
- Validacion Zod
- Estados de carga/error
- Eliminacion optimista en UI

## Import workflow

`/import`:

1. Upload PDF/EPUB.
2. `POST /api/metadata/extract`.
3. Muestra metadata con badge `AI suggestion`.
4. Usuario edita campos; badge pasa a `User edited`.
5. Enriquece por ISBN con `GET /api/enrichment/isbn/{isbn}`.
6. Usuario selecciona relaciones existentes del catalogo.
7. Guarda via `book-catalog-service`.

La IA nunca guarda directamente.

## Book AI assist

En el formulario de libro:

- Find metadata by ISBN
- Suggest tags
- Generate summary
- Detect duplicates

Los resultados se presentan como sugerencias. El usuario decide aceptar.

Badges:

- `Catalog value`
- `AI suggestion`
- `User edited`

## AI SDK assistant

`/assistant` implementa:

- historial de conversacion
- streaming
- markdown
- prompts sugeridos
- auto-scroll
- indicador de loading
- visualizacion de tool execution

Tools AI SDK:

- `semanticSearchBooks`
- `recommendBooks`
- `generateReadingPlan`
- `suggestTags`
- `summarizeBook`
- `findBookByISBN`

Cada tool llama a `book-intelligence-service`; el LLM no accede a base ni a `book-catalog-service` directamente.

## Docker

`Dockerfile`:

- `node:22-alpine` para deps, build y runtime.
- `npm ci`.
- `npm run build`.
- Copia standalone output.
- Ejecuta como usuario no root `nextjs`.
- Expone `3000`.

Compose:

```bash
cd frontend
docker compose up --build
```

## Tests

Actualmente:

- `npm run lint`
- `npm run build`

Pendiente:

- tests unitarios de componentes
- tests de Server Actions
- tests e2e para CRUD/import/chat

## Mejoras sugeridas

- Agregar Playwright para flujos principales.
- Agregar Vitest/Testing Library.
- Configurar provider AI alternativo.
- Agregar persistencia de memoria de chat.
- Agregar auth si los backends incorporan usuarios.
