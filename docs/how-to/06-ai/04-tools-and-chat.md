# 06.04 - Tools y chat

## Tools AI SDK del frontend

Archivo:

```text
frontend/lib/ai/chat-tools.js
```

Tools:

| Tool | Endpoint inteligencia |
|---|---|
| `semanticSearchBooks` | `POST /api/ai/semantic-search` |
| `recommendBooks` | `POST /api/ai/recommendations` |
| `generateReadingPlan` | `POST /api/ai/reading-plan` |
| `suggestTags` | `POST /api/ai/tags` |
| `summarizeBook` | `POST /api/ai/summary` |
| `findBookByISBN` | `GET /api/enrichment/isbn/{isbn}` |

Cada tool tiene:

- `description`
- `inputSchema` con Zod
- `execute` que llama a `intelligenceApi`

## Como decide AI SDK invocar tools

El modelo recibe:

- Mensajes de usuario.
- Prompt de sistema.
- Nombres, descripciones y schemas de tools.

Cuando el modelo considera que necesita datos externos, genera una llamada de tool con input validable. AI SDK ejecuta la funcion `execute` en el servidor y devuelve el resultado al modelo. Luego el modelo redacta una respuesta final.

## Visualizacion en UI

`AssistantWorkspace` renderiza partes:

- `text`: markdown.
- `tool-*`: panel con nombre de tool, input y output.

Estados visibles:

- `input-streaming`
- `input-available`
- `output-available`
- `output-error`

## Por que el LLM no consulta bases directamente

El LLM no tiene credenciales, driver, ni URL de base. Solo recibe tools controladas. Esto permite:

- auditar que operaciones puede ejecutar;
- evitar escrituras accidentales;
- mantener `book-catalog-service` como fuente de verdad;
- desacoplar frontend/LLM del esquema de base.

## Relacion con acciones IA del formulario

Ademas del chat, `BookAiAssist` ofrece botones IA dentro del formulario de libro. Esos botones tambien llaman `book-intelligence-service`, pero no usan AI SDK. Son acciones guiadas y revisadas por usuario.
