# Estrategia de testing

## Objetivo

Definir como probar un servicio que integra archivos, HTTP externo, catalogo e IA.

## Explicacion conceptual

Los tests deben ser rapidos, repetibles y deterministas. En sistemas con IA y APIs externas, eso implica mockear proveedores y no depender de internet ni de modelos reales. Se separan niveles:

- Unit tests para reglas puras.
- Tests de servicios con mocks.
- Tests de controladores.
- Tests de integracion con WireMock/Testcontainers cuando aporte valor.

## Como se aplica en este proyecto

Ya existen tests para:

- `IsbnUtils`.
- `SemanticSearchService`.
- `TagGenerationService`.
- `HealthController`.

El `pom.xml` incluye dependencias listas para ampliar pruebas con WireMock y Testcontainers.

## Diagrama

```mermaid
flowchart TD
    UNIT[Unit tests] --> FAST[Rapidos]
    SERVICE[Service tests + mocks] --> DET[Deterministicos]
    INTEGRATION[WireMock/Testcontainers] --> CONTRACT[Contratos]
```

## Buenas practicas

- Mockear LLMs y APIs externas.
- Usar archivos pequenos de prueba.
- Probar fallbacks.
- Cubrir errores y no solo casos felices.

## Errores comunes

- Tests que llaman a Open Library real.
- Tests que requieren Ollama instalado.
- No probar archivos corruptos.
- No verificar Problem Details.

## Preguntas de repaso

1. Por que no conviene depender de internet en tests?
2. Que casos deben probarse en ISBN?
3. Que test cubriria una caida del catalogo?

## Ejercicios sugeridos

1. Agregar un test para `EnrichmentService` con clientes mockeados.
2. Crear un PDF minimo de prueba para metadata.
