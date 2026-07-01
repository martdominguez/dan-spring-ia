# 07.01 - Estrategia de testing

## Objetivo

La plataforma combina:

- logica deterministica de catalogo;
- integracion REST entre servicios;
- extraccion de archivos;
- IA con modelos opcionales;
- frontend con Server Components, Server Actions y chat streaming.

Por eso conviene separar tests por tipo.

## Estado actual

| Proyecto | Estado |
|---|---|
| `book-catalog-service` | Tests unitarios, WebMvc y repositorio con Testcontainers. |
| `book-intelligence-service` | Tests unitarios/WebMvc para health, ISBN, fallback tags y semantic search con mocks. |
| `frontend` | Lint y build verificados; tests automatizados pendientes. |

## Piramide sugerida

1. Unit tests para validaciones, mappers, servicios y utilidades.
2. WebMvc tests para controllers.
3. Repository tests con Testcontainers.
4. Contract tests entre inteligencia y catalogo.
5. Component tests frontend.
6. E2E para flujos principales.

## Que mockear

- Modelos IA: mockear o usar fallbacks para tests deterministas.
- Open Library y Google Books: WireMock.
- `book-catalog-service` desde inteligencia: mock/contract tests.
- Navegador frontend: Playwright para e2e.

## Que requiere servicios externos

- Testcontainers requiere Docker.
- Ollama requiere modelos descargados, pero no deberia ser requisito para tests unitarios.
- Chat AI SDK requiere `OPENAI_API_KEY`; no deberia ejecutarse en tests por defecto sin mock.
