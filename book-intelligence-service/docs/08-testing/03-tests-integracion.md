# Tests de integracion

## Objetivo

Explicar cuando usar tests de integracion y que dependencias conviene simular.

## Explicacion conceptual

Un test de integracion verifica que varias piezas colaboren correctamente. Puede levantar Spring, probar controladores con MockMvc o simular servicios HTTP con WireMock. No debe depender de internet ni de un modelo real.

## Como se aplica en este proyecto

Escenarios utiles:

- `MetadataController` con upload multipart.
- `EnrichmentController` usando WireMock para Open Library y Google Books.
- `CatalogClient` contra WireMock.
- Problem Details ante errores downstream.

Testcontainers puede servir si se agrega persistencia propia, como pgvector en una evolucion futura.

## Diagrama

```mermaid
flowchart LR
    TEST[Test Spring] --> APP[book-intelligence-service]
    APP --> WM[WireMock APIs externas]
    APP --> MOCKCAT[WireMock catalog]
```

## Buenas practicas

- Simular respuestas externas representativas.
- Testear timeouts y errores HTTP.
- Verificar status y body.
- Mantener integracion acotada al contrato.

## Errores comunes

- Llamar APIs reales.
- Hacer tests lentos sin necesidad.
- No resetear stubs entre tests.
- Probar demasiadas cosas en un solo caso.

## Preguntas de repaso

1. Que aporta WireMock?
2. Cuando usarias Testcontainers en este servicio?
3. Que diferencia hay entre MockMvc y test unitario?

## Ejercicios sugeridos

1. Crear un test de `GET /api/enrichment/isbn/{isbn}` con WireMock.
2. Simular un timeout del catalogo.
