# Tools expuestos

## Objetivo

Conocer las tools MCP actuales y que responsabilidad tiene cada una.

## Explicacion conceptual

Una buena tool MCP debe tener un nombre que indique accion y dominio. Tambien debe devolver datos estructurados para que el cliente pueda usar la respuesta en pasos siguientes.

## Como se aplica en este proyecto

Tools actuales:

| Tool | Responsabilidad |
| --- | --- |
| `searchBooks` | Buscar libros por consulta natural usando busqueda semantica. |
| `findBookByIsbn` | Encontrar un libro del catalogo por ISBN. |
| `recommendBooks` | Recomendar libros del catalogo para un prompt. |
| `generateReadingPlan` | Crear un plan usando libros del catalogo. |
| `suggestTags` | Sugerir tags normalizados desde metadata basica. |
| `summarizeBookMetadata` | Resumir metadata y temas clave. |

## Diagrama

```mermaid
flowchart TD
    T[BookIntelligenceTools] --> A[searchBooks]
    T --> B[findBookByIsbn]
    T --> C[recommendBooks]
    T --> D[generateReadingPlan]
    T --> E[suggestTags]
    T --> F[summarizeBookMetadata]
```

## Buenas practicas

- Mantener tools de lectura separadas de tools de escritura.
- Usar parametros explicitos: `query`, `isbn`, `learningGoal`.
- No exponer API keys ni configuracion interna.
- Documentar que recomendaciones usan solo catalogo.

## Errores comunes

- Nombres como `doStuff` o `process`.
- Tools que retornan strings largos sin estructura.
- Tools que mezclan busqueda, modificacion y enriquecimiento en una llamada.

## Preguntas de repaso

1. Que tool usarias para buscar por ISBN?
2. Que tool puede requerir modelo de IA?
3. Cuales dependen del catalogo?

## Ejercicios sugeridos

1. Escribir tres prompts que un cliente podria transformar en llamada MCP.
2. Proponer una tool `extractMetadata` y discutir seguridad de upload via MCP.
