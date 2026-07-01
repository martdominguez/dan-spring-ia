# 06.05 - MCP

MCP esta preparado en `book-intelligence-service` mediante Spring AI MCP Server WebMVC.

## Dependencia

```xml
<artifactId>spring-ai-starter-mcp-server-webmvc</artifactId>
```

## Registro de tools

Clase:

```text
com.example.bookintelligence.config.McpToolConfig
```

Registra:

```java
MethodToolCallbackProvider.builder().toolObjects(tools).build()
```

## Tools expuestas

Clase:

```text
com.example.bookintelligence.mcp.BookIntelligenceTools
```

Metodos con `@Tool`:

- `searchBooks(String query)`
- `findBookByIsbn(String isbn)`
- `recommendBooks(String prompt)`
- `generateReadingPlan(String learningGoal, String availableTime, String currentKnowledgeLevel)`
- `suggestTags(String title, String description)`
- `summarizeBookMetadata(String title, String description)`

## Flujo conceptual

```mermaid
flowchart LR
    Client[MCP client externo] --> Server[Spring AI MCP Server]
    Server --> Tools[BookIntelligenceTools]
    Tools --> Services[Servicios internos]
    Services --> Catalog[book-catalog-service]
```

## Estado real

- Las tools estan implementadas.
- La configuracion base de MCP esta en el servicio.
- La documentacion de conexion fina con clientes MCP externos existe en `book-intelligence-service/docs/05-mcp`.
- Pendiente en la documentacion de plataforma: validar un flujo end-to-end con un cliente MCP real dentro de este repo.

## Diferencia con AI SDK tools

- MCP tools viven en `book-intelligence-service` y sirven a clientes externos compatibles con MCP.
- AI SDK tools viven en `frontend/lib/ai/chat-tools.js` y son usadas por el chat Next.js.
- Ambas superficies llaman logica de inteligencia, pero tienen clientes y protocolos distintos.
