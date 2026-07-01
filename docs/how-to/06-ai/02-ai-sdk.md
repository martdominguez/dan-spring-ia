# 06.02 - AI SDK

El frontend usa AI SDK para el chat conversacional en `/assistant`.

## Dependencias verificadas

En `frontend/package.json`:

- `ai@7.0.9`
- `@ai-sdk/openai@4.0.4`
- `@ai-sdk/react@4.0.10`
- `react-markdown`
- `remark-gfm`

AI SDK v7 requiere Node `>=22`.

## Route Handler

Archivo:

```text
frontend/app/api/chat/route.js
```

Usa:

- `streamText()`
- `convertToModelMessages()`
- `createUIMessageStreamResponse()`
- `toUIMessageStream()`
- `isStepCount(6)`
- `openai(process.env.AI_ASSISTANT_MODEL || "gpt-4.1-mini")`

## Flujo

```mermaid
sequenceDiagram
    participant UI as AssistantWorkspace
    participant API as /api/chat
    participant SDK as AI SDK streamText
    participant LLM as OpenAI
    participant TOOL as AI SDK tools
    participant INT as book-intelligence-service

    UI->>API: messages
    API->>SDK: streamText(model, system, messages, tools)
    SDK->>LLM: prompt + tool schemas
    LLM->>TOOL: tool call
    TOOL->>INT: REST
    INT-->>TOOL: JSON
    TOOL-->>LLM: result
    LLM-->>UI: UI message stream
```

## UI

Archivo:

```text
frontend/components/ai/assistant-workspace.jsx
```

Incluye:

- `useChat`
- `DefaultChatTransport`
- historial de conversacion
- streaming
- markdown con `react-markdown`
- prompts sugeridos
- auto-scroll
- boton Stop
- visualizacion de partes `tool-*`

## Variables

| Variable | Uso |
|---|---|
| `OPENAI_API_KEY` | API key usada por `@ai-sdk/openai`. |
| `AI_ASSISTANT_MODEL` | Modelo del chat. Default `gpt-4.1-mini`. |

## Separacion de responsabilidades

El LLM no accede a la base ni al catalogo. El prompt de sistema le indica no guardar ni borrar datos. Cuando necesita informacion del catalogo, debe invocar tools, y esas tools llaman a `book-intelligence-service`.
