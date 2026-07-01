# MCP server en Spring AI

## Objetivo

Explicar como Spring AI permite publicar tools MCP desde una aplicacion Spring Boot.

## Explicacion conceptual

Un servidor MCP registra tools y las ofrece a clientes compatibles. Spring AI simplifica el registro usando anotaciones sobre beans Spring. La descripcion de cada tool importa porque ayuda al cliente de IA a decidir cuando invocarla.

Los parametros deben ser simples y expresivos. Para flujos complejos, conviene usar DTOs o separar tools pequenas.

## Como se aplica en este proyecto

`BookIntelligenceTools` es un `@Component`. Cada metodo publico anotado con `@Tool` delega a servicios existentes:

- `SemanticSearchService`.
- `RecommendationService`.
- `TagGenerationService`.
- `SummaryGenerationService`.
- `CatalogClient`.

Esto mantiene una sola implementacion del caso de uso.

## Diagrama

```mermaid
sequenceDiagram
    participant Client as MCP client
    participant Server as Spring AI MCP Server
    participant Tool as BookIntelligenceTools
    participant Svc as Service layer
    Client->>Server: call tool
    Server->>Tool: invoke method
    Tool->>Svc: delegate
    Svc-->>Tool: DTO
    Tool-->>Server: DTO
    Server-->>Client: structured result
```

## Buenas practicas

- Describir precondiciones en la descripcion.
- Mantener tools idempotentes cuando sea posible.
- Reutilizar validaciones de servicios.
- Versionar nombres si cambia el contrato.

## Errores comunes

- Poner logica de negocio dentro del metodo anotado.
- Exponer entidades internas.
- No pensar en schema de entrada y salida.
- Usar tools demasiado genericas.

## Preguntas de repaso

1. Que hace la anotacion `@Tool`?
2. Por que las tools delegan en servicios?
3. Que pasa si una tool llama al catalogo y este esta caido?

## Ejercicios sugeridos

1. Agregar una descripcion mas precisa a `generateReadingPlan`.
2. Disenar una prueba manual de una tool MCP.
