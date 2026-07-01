# 02 - Arquitectura

## Vista general

```mermaid
flowchart TD
    Browser[Navegador] --> FE[Next.js App Router]
    FE -->|Server Components / Server Actions| CAT[book-catalog-service]
    FE -->|Server Actions / REST| INT[book-intelligence-service]
    FE -->|/api/chat| SDK[AI SDK route handler]
    SDK -->|AI SDK tools| INT
    INT -->|WebClient REST| CAT
    CAT -->|JPA/Flyway| PG[(PostgreSQL)]
    INT -->|WebClient| OL[Open Library]
    INT -->|WebClient| GB[Google Books]
    INT -->|Spring AI| MODEL[Ollama u OpenAI]
```

## Flujo frontend-to-backend

```mermaid
sequenceDiagram
    participant U as Usuario
    participant FE as Next.js Frontend
    participant CAT as book-catalog-service
    participant INT as book-intelligence-service

    U->>FE: Navega o envia formulario
    alt CRUD tradicional
        FE->>CAT: REST catalog-api.js
        CAT-->>FE: DTOs / Page
    else Accion IA asistida
        FE->>INT: REST intelligence-api.js
        INT-->>FE: Sugerencia
        U->>FE: Acepta o edita
        FE->>CAT: Guarda solo por catalog-api.js
    end
```

## Flujo CRUD

```mermaid
flowchart LR
    UI[Pantallas Books/Authors/etc.] --> SA[Server Actions catalog-actions.js]
    SA --> API[lib/catalog-api.js]
    API --> CTRL[Controllers REST]
    CTRL --> SVC[Services]
    SVC --> REPO[Spring Data JPA]
    REPO --> DB[(PostgreSQL)]
```

El CRUD se mantiene separado de IA. El usuario crea, edita y borra datos solamente contra `book-catalog-service`.

## Flujo del asistente AI SDK

```mermaid
sequenceDiagram
    participant U as Usuario
    participant FE as /assistant
    participant CHAT as app/api/chat/route.js
    participant LLM as OpenAI via AI SDK
    participant TOOL as AI SDK Tool
    participant INT as book-intelligence-service

    U->>FE: Mensaje
    FE->>CHAT: UI messages
    CHAT->>LLM: streamText + system prompt + tools
    LLM->>TOOL: Decide invocar tool
    TOOL->>INT: REST
    INT-->>TOOL: Resultado
    TOOL-->>LLM: Tool result
    LLM-->>FE: Respuesta streaming
```

## Flujo de importacion de metadata

```mermaid
flowchart TD
    A[/Usuario sube PDF o EPUB/] --> B[POST /api/metadata/extract]
    B --> C[Mostrar metadata extraida]
    C --> D[Usuario edita campos]
    D --> E{Hay ISBN?}
    E -->|si| F[GET /api/enrichment/isbn/{isbn}]
    F --> G[Merge de metadata]
    E -->|no| H[Continuar sin enriquecimiento]
    G --> I[Seleccionar relaciones existentes]
    H --> I
    I --> J[Confirmar]
    J --> K[POST /api/books]
```

## Flujo busqueda semantica y recomendaciones

```mermaid
flowchart TD
    FE[Frontend o AI SDK tool] --> INT[/api/ai/semantic-search o recommendations]
    INT --> CC[CatalogClient]
    CC --> CAT[book-catalog-service]
    INT --> EMB[EmbeddingService]
    EMB -->|si existe| MODEL[EmbeddingModel Spring AI]
    EMB -->|fallback| HASH[hashedEmbedding 128 dimensiones]
    INT --> RANK[Cosine similarity en memoria]
    RANK --> FE
```

**Implementacion parcial:** el cliente actual de inteligencia necesita adaptacion porque intenta leer arrays desde `/api/books`, mientras el catalogo devuelve paginas Spring.

## Flujo MCP

```mermaid
flowchart LR
    MCP[MCP client] --> MCPServer[Spring AI MCP Server WebMVC]
    MCPServer --> Provider[MethodToolCallbackProvider]
    Provider --> Tools[BookIntelligenceTools]
    Tools --> Services[Servicios de inteligencia]
    Services --> CAT[book-catalog-service]
```

MCP esta implementado a nivel de tools Spring AI. La documentacion de conexion real de clientes externos esta en los docs propios de `book-intelligence-service` y queda como extension de uso para la plataforma integrada.

## Principios demostrados

- Separacion de responsabilidades por microservicio.
- Contratos REST con DTOs.
- Persistencia relacional con JPA + Flyway.
- Validacion en frontend, backend y base.
- Server Components y Server Actions en Next.js.
- IA como asistencia revisable, no como escritura automatica.
- Tool calling con AI SDK.
- MCP como superficie externa de herramientas.
- Fallbacks educativos para IA cuando no hay modelo disponible.
