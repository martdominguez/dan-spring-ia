# Enriquecimiento con Open Library y Google Books

## Objetivo

Estudiar como se completan datos de un libro usando APIs externas y como se combinan resultados.

## Explicacion conceptual

Las APIs bibliograficas externas permiten obtener titulo, autores, editorial, fecha de publicacion, descripcion, categorias, paginas y portada. Son utiles cuando el archivo local trae metadata pobre. Sin embargo, no son fuentes perfectas: pueden tener datos incompletos, ediciones distintas o respuestas inconsistentes.

Una estrategia robusta usa normalizacion, timeouts, fallback y confianza. No se debe copiar ciegamente todo lo que devuelve una API.

## Como se aplica en este proyecto

`EnrichmentService` normaliza y valida ISBN, consulta `OpenLibraryClient` y `GoogleBooksClient`, y luego:

- Si ambas fallan, retorna fuente `No external source` con confianza `0.0`.
- Si solo una responde, devuelve esa respuesta.
- Si ambas responden, fusiona campos y listas.

Open Library se consulta con `/api/books?bibkeys=ISBN:{isbn}&format=json&jscmd=data`. Google Books se consulta con `/volumes?q=isbn:{isbn}`.

```mermaid
sequenceDiagram
    participant API as EnrichmentService
    participant OL as Open Library
    participant GB as Google Books
    API->>API: normalizeOrThrow(isbn)
    API->>OL: findByIsbn
    API->>GB: findByIsbn
    API->>API: merge o fallback
```

## Buenas practicas

- Usar timeouts de conexion y lectura.
- Atrapar errores externos y degradar de forma controlada.
- Normalizar respuestas a un DTO interno.
- Mantener trazabilidad con el campo `source`.
- Combinar listas sin duplicados.

## Errores comunes

- Tratar una API externa como fuente de verdad.
- No diferenciar ausencia de datos de error de red.
- Romper el endpoint si una fuente responde lento.
- No indicar confianza del enriquecimiento.

## Preguntas de repaso

1. Que datos puede aportar cada API?
2. Por que conviene consultar mas de una fuente?
3. Que hace el servicio si ambas fuentes fallan?

## Ejercicios sugeridos

1. Mockear Open Library con WireMock y devolver un libro parcial.
2. Comparar respuesta de un mismo ISBN en ambas fuentes y discutir diferencias.
