# Mocks para IA y APIs externas

## Objetivo

Aprender a probar integraciones con modelos y servicios externos sin depender de ellos.

## Explicacion conceptual

Un mock reemplaza una dependencia por una version controlada. En IA, esto es clave porque un modelo puede devolver salidas distintas entre ejecuciones. En APIs externas, evita fallos por red, rate limits o datos cambiantes.

## Como se aplica en este proyecto

Para IA se puede mockear `StructuredAiClient` o `EmbeddingModel`. Para APIs externas se pueden mockear `OpenLibraryClient`, `GoogleBooksClient` o usar WireMock para probar el cliente HTTP real.

Casos que deben probarse:

- IA devuelve JSON valido.
- IA devuelve JSON invalido y se usa fallback.
- Open Library responde y Google Books no.
- Ambas APIs fallan.
- Catalogo retorna 404 en `findByIsbn`.

## Buenas practicas

- Fijar respuestas JSON exactas.
- Probar fallbacks como comportamiento esperado.
- Simular errores, no solo exito.
- Evitar snapshots grandes de respuestas externas.

## Errores comunes

- Testear contra modelos reales.
- Mockear tanto que no se prueba el contrato.
- No cubrir respuestas incompletas.
- Ignorar diferencias de latencia y timeout.

## Preguntas de repaso

1. Por que un LLM real no es buen dependency para unit tests?
2. Que diferencia hay entre mockear cliente y usar WireMock?
3. Que fallback deberia probarse en tags?

## Ejercicios sugeridos

1. Mockear `StructuredAiClient` para devolver tags.
2. Crear un WireMock stub de Google Books sin `items`.
