# Book Library Frontend

Production-oriented Next.js frontend for the Book Library project. The app communicates with `book-catalog-service` for traditional CRUD and `book-intelligence-service` for AI-assisted suggestions.

## Platform Documentation

Complete Spanish documentation for the full three-project platform is available at:

- [`../docs/how-to/README.md`](../docs/how-to/README.md)
- [`../docs/how-to/03-services/03-nextjs-frontend.md`](../docs/how-to/03-services/03-nextjs-frontend.md)
- [`../docs/how-to/06-ai/02-ai-sdk.md`](../docs/how-to/06-ai/02-ai-sdk.md)
- [`../docs/how-to/05-api/03-frontend-routes.md`](../docs/how-to/05-api/03-frontend-routes.md)

Frontend tests are still pending; current verification is `npm run lint` and `npm run build`.

## Stack

- Next.js 16 App Router
- React 19
- JavaScript
- Tailwind CSS
- shadcn/ui-style local components
- Lucide Icons
- React Hook Form
- Zod
- AI SDK
- OpenAI provider for the chat model

## Running Locally

```bash
cp .env.example .env.local
npm install
npm run dev
```

Set both backend URLs:

```bash
NEXT_PUBLIC_CATALOG_API=http://localhost:8080
NEXT_PUBLIC_INTELLIGENCE_API=http://localhost:8081
OPENAI_API_KEY=your-key
AI_ASSISTANT_MODEL=gpt-4.1-mini
```

Open `http://localhost:3000`.

AI SDK v7 requires Node 22 or newer. The Dockerfile already uses Node 22.

## Architecture Overview

- `app/` contains routes, route-level loading/error states, and Server Actions.
- `components/layout/` contains the responsive shell with sidebar, top bar, main area, and footer.
- `components/forms/` contains React Hook Form client components.
- `components/entities/` contains reusable CRUD management UI for simple catalog entities.
- `components/books/` contains book-specific table/detail UI.
- `components/ui/` contains shadcn/ui-style primitives used by the app.
- `components/ai/` contains user-reviewed AI suggestion UI.
- `components/import/` contains the PDF/EPUB import workflow.
- `lib/catalog-api.js` is the REST client for traditional catalog CRUD.
- `lib/intelligence-api.js` is the REST client for AI-assisted extraction, enrichment, search, and recommendations.
- `lib/ai/chat-tools.js` defines AI SDK tools that call only `book-intelligence-service`.
- `lib/schemas.js` contains Zod validation matching backend DTOs.
- `hooks/` is reserved for small client hooks as the UI grows.

## Server Components

Reads are implemented in Server Components whenever possible. Pages call `catalogApi` directly, render with backend data, and send plain props to client components only when browser state is needed.

Examples:

- `app/books/page.js` fetches paginated books on the server.
- `app/books/[id]/page.js` fetches one book on the server.
- `app/dashboard/page.js` fetches count summaries on the server.

## Server Actions

Mutations use Server Actions in `app/actions/catalog-actions.js`. They validate input with Zod, call the catalog REST API, and revalidate affected pages. AI calls use `app/actions/intelligence-actions.js` and return suggestions only.

## REST Communication

Catalog REST communication goes through `lib/catalog-api.js`.

Configured base URL:

```bash
NEXT_PUBLIC_CATALOG_API=http://localhost:8080
```

Implemented resources:

- Books: list, search, details, create, edit, delete
- Authors: list, create, edit, delete
- Publishers: list, create, edit, delete
- Categories: list, create, edit, delete
- Tags: list, create, edit, delete

The app supports Spring pageable parameters: `page`, `size`, and `sort`.

## Intelligence Communication

AI-assisted communication goes through `lib/intelligence-api.js`.

Configured base URL:

```bash
NEXT_PUBLIC_INTELLIGENCE_API=http://localhost:8081
```

Implemented intelligence features:

- `POST /api/metadata/extract` for PDF/EPUB metadata extraction.
- `GET /api/enrichment/isbn/{isbn}` for ISBN enrichment.
- `POST /api/metadata/suggest` for duplicate detection and metadata suggestions.
- `POST /api/ai/tags` for tag suggestions.
- `POST /api/ai/summary` for summary generation.
- `POST /api/ai/semantic-search` for semantic catalog search.
- `POST /api/ai/recommendations` for recommendations.
- `POST /api/ai/reading-plan` for reading plans.

## AI SDK Chat Assistant

The `/assistant` page uses AI SDK chat streaming:

- The browser uses `useChat` from `@ai-sdk/react`.
- `app/api/chat/route.js` receives UI messages.
- The route calls `streamText()` with the configured model.
- The response is returned as a UI message stream.
- The UI renders streaming markdown and tool execution parts.

The assistant complements the traditional screens. It can help users explore the catalog, ask for recommendations, generate reading plans, summarize supplied book metadata, suggest tags, and enrich ISBN metadata.

## Tool Calling

AI SDK tool calling works by giving the model a set of named tools with descriptions and Zod input schemas. When the model decides a tool is needed, AI SDK validates the generated input, executes the tool on the server, and returns the result to the model as part of the same streaming response. The model then uses that result to answer the user.

Defined tools:

- `semanticSearchBooks`
- `recommendBooks`
- `generateReadingPlan`
- `suggestTags`
- `summarizeBook`
- `findBookByISBN`

Each tool calls `book-intelligence-service` through `lib/intelligence-api.js`. The LLM never receives database credentials and never queries `book-catalog-service` directly.

## Why CRUD and AI Stay Separate

`book-catalog-service` remains the source of truth for books, authors, publishers, categories, and tags. `book-intelligence-service` produces suggestions only. This separation keeps deterministic catalog writes independent from probabilistic AI output and makes the project easier to teach: students can reason about CRUD, validation, and persistence without mixing those concerns with AI workflows.

The full request path is:

```text
Traditional CRUD -> book-catalog-service
AI assistant -> AI SDK -> book-intelligence-service -> Spring AI
```

The backend remains the source of truth because catalog persistence still happens only through catalog REST endpoints and the existing forms/actions.

## Why AI Never Directly Saves Data

AI-generated values are always shown as suggestions. The user must explicitly accept fields, review the final form, and confirm the catalog save. This avoids accidental writes from incorrect extraction, enrichment, hallucinated summaries, or overly broad tag suggestions.

## Import Workflow

The `/import` page follows this flow:

1. Upload a PDF or EPUB.
2. Call `POST /api/metadata/extract` on `book-intelligence-service`.
3. Display extracted metadata with AI-generated badges.
4. Allow user edits, changing those fields to user-edited badges.
5. Call `GET /api/enrichment/isbn/{isbn}` when an ISBN is available.
6. Merge enrichment into the editable metadata.
7. Let the user select existing catalog authors, publisher, categories, and tags.
8. Save the confirmed book through `book-catalog-service`.

## Docker

```bash
docker compose up --build
```

The Dockerfile uses a multi-stage build, Next.js standalone output, and a non-root runtime user.

## Future Roadmap

- Add AI SDK streaming UI where useful.
- Add richer book recommendation workflows.
- Add voice input and spoken responses.
- Add vision-based cover or page analysis.
- Add an MCP client surface.
- Add multiple AI provider selection.
- Add chat memory.
- Add agent workflows.
- Add authentication/authorization if the backend introduces users.
- Add end-to-end tests once API fixtures are stable.
