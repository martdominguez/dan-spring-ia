# Introduccion a MCP

## Objetivo

Entender que es Model Context Protocol y por que es util para exponer capacidades del backend a clientes de IA.

## Explicacion conceptual

MCP define una forma estandar para que clientes de IA descubran y ejecuten herramientas. Una tool MCP es una funcion con nombre, descripcion, parametros y salida estructurada. A diferencia de una API REST orientada a recursos HTTP, una tool esta pensada para que un agente la invoque durante una tarea.

REST y MCP pueden coexistir. REST sigue siendo ideal para frontend, integraciones tradicionales y documentacion OpenAPI. MCP es util cuando un cliente como Codex necesita llamar capacidades del backend como herramientas.

## Como se aplica en este proyecto

El servicio incluye `spring-ai-starter-mcp-server-webmvc`. Las tools se definen en `BookIntelligenceTools` con anotaciones `@Tool`.

```java
@Tool(description = "Search books in the catalog using a natural language query.")
public SemanticSearchResponse searchBooks(String query) {
    return semanticSearchService.search(query);
}
```

## Diagrama

```mermaid
flowchart LR
    CODEX[Codex / MCP client] --> MCP[MCP Server]
    MCP --> TOOLS[BookIntelligenceTools]
    TOOLS --> SERVICES[Servicios de aplicacion]
    SERVICES --> CAT[Catalog service]
```

## Buenas practicas

- Usar nombres de tools verbales y claros.
- Exponer capacidades, no detalles internos.
- Devolver JSON estructurado.
- Reutilizar la capa de servicios existente.
- Evitar exponer datos sensibles o innecesarios.

## Errores comunes

- Crear tools con nombres ambiguos.
- Devolver texto libre cuando el cliente necesita estructura.
- Duplicar logica REST en MCP.
- Exponer operaciones destructivas sin controles.

## Preguntas de repaso

1. En que se diferencia una tool MCP de un endpoint REST?
2. Por que MCP reutiliza servicios existentes?
3. Que datos no deberian exponerse?

## Ejercicios sugeridos

1. Comparar `POST /api/ai/semantic-search` con la tool `searchBooks`.
2. Disenar una nueva tool de solo lectura para estadisticas del catalogo.
