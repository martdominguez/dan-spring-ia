# DTOs y validaciones

## Objetivo

Entender por que la API usa DTOs y como se validan entradas.

## Explicacion conceptual

Un DTO define el contrato externo de una API. No debe confundirse con una entidad interna. Los DTOs permiten evolucionar la representacion publica, ocultar detalles de persistencia y validar datos en el borde del sistema.

Bean Validation permite expresar restricciones como `@NotBlank` y hacer que Spring devuelva error antes de ejecutar el caso de uso.

## Como se aplica en este proyecto

`ApiDtos` agrupa records como:

- `MetadataExtractionResponse`.
- `EnrichedBookMetadata`.
- `TagRequest` y `TagResponse`.
- `SummaryRequest` y `SummaryResponse`.
- `SemanticSearchRequest` y `SemanticSearchResponse`.
- `RecommendationRequest` y `RecommendationResponse`.
- `ReadingPlanRequest` y `ReadingPlanResponse`.
- `CatalogBook`.

Ejemplo:

```java
public record SemanticSearchRequest(@NotBlank String query) {}
```

## Buenas practicas

- Validar entradas requeridas en DTOs.
- Mantener nombres de campos estables.
- Separar DTOs de request y response cuando cambian por motivos distintos.
- No exponer entidades JPA ni clases de proveedores externos.

## Errores comunes

- Permitir strings vacios en prompts obligatorios.
- Meter toda la API en `Map<String,Object>`.
- Reutilizar DTOs internos como contrato publico.
- No documentar valores posibles como `difficultyLevel`.

## Preguntas de repaso

1. Por que `CatalogBook` es un DTO local?
2. Que requests usan `@NotBlank`?
3. Que ventaja tienen los records para DTOs?

## Ejercicios sugeridos

1. Agregar validacion de tamano maximo para prompts.
2. Separar `ApiDtos` en archivos individuales como refactor opcional.
