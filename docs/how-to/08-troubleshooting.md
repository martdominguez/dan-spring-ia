# 08 - Troubleshooting

## PostgreSQL no responde

Sintomas:

- `Connection refused`
- catalogo no arranca

Solucion:

```bash
cd book-catalog-service
docker compose up -d postgres
docker logs book-catalog-postgres
```

Verificar variables:

```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/book_catalog
SPRING_DATASOURCE_USERNAME=book_catalog
SPRING_DATASOURCE_PASSWORD=book_catalog
```

## Puerto ocupado

Puertos usados:

- `5432`: PostgreSQL
- `8080`: catalogo
- `8081`: inteligencia
- `3000`: frontend
- `11434`: Ollama

Solucion: detener proceso o cambiar `SERVER_PORT` / `PORT`.

## Docker build falla

Revisar:

```bash
docker system df
docker compose build --no-cache
```

Backends requieren descargar dependencias Maven. Frontend requiere Node 22.

## Ollama no reachable desde Docker

Usar:

```bash
OLLAMA_BASE_URL=http://host.docker.internal:11434
```

En Linux, confirmar que Compose tenga:

```yaml
extra_hosts:
  - "host.docker.internal:host-gateway"
```

## Modelo Ollama no existe

Sintoma: error de modelo no encontrado.

Solucion:

```bash
ollama pull qwen3:4b
ollama pull nomic-embed-text
```

## OpenAI API key faltante

Frontend `/assistant` usa `@ai-sdk/openai`.

Configurar:

```bash
OPENAI_API_KEY=sk-...
AI_ASSISTANT_MODEL=gpt-4.1-mini
```

En `book-intelligence-service`, OpenAI Spring AI esta deshabilitado por defecto; no alcanza con setear `OPENAI_API_KEY` si no se ajusta `OPENAI_ENABLED` y `SPRING_AUTOCONFIGURE_EXCLUDE`.

## Catalog service unavailable

Sintoma en frontend o inteligencia:

- `Catalog service is unavailable`
- `Catalog service unavailable`

Verificar:

```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8080/swagger-ui.html
```

Si inteligencia corre local:

```bash
BOOK_CATALOG_SERVICE_URL=http://localhost:8080
```

Si corre en Docker contra host:

```bash
BOOK_CATALOG_SERVICE_URL=http://host.docker.internal:8080
```

## Frontend no llega al backend

Verificar `.env.local`:

```bash
NEXT_PUBLIC_CATALOG_API=http://localhost:8080
NEXT_PUBLIC_INTELLIGENCE_API=http://localhost:8081
```

Reiniciar dev server despues de cambiar env:

```bash
npm run dev
```

## Swagger no carga

URLs:

```text
http://localhost:8080/swagger-ui.html
http://localhost:8081/swagger-ui.html
```

Si no carga, verificar que el servicio arranco y que no hay puerto ocupado.

## CORS

La implementacion actual no muestra configuracion CORS dedicada. Como Next.js usa Server Components, Server Actions y route handlers del servidor, muchas llamadas REST ocurren server-side y no pasan por CORS del navegador.

Si se agregan llamadas directas browser -> backend, puede ser necesario configurar CORS en Spring.

## Busqueda semantica/recomendaciones fallan

Brecha real:

- `CatalogClient` espera arrays, pero el catalogo devuelve `Page`.
- `findByIsbn` espera endpoint `/api/books/isbn/{isbn}` pendiente.

Solucion recomendada:

- adaptar `CatalogClient` para leer `content`;
- usar `/api/books/search?isbn=...`;
- o agregar endpoints especificos en catalogo.

## Node version

AI SDK v7 requiere Node 22+.

Verificar:

```bash
node --version
```

Docker frontend ya usa `node:22-alpine`.
