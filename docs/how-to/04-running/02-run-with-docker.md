# 04.02 - Ejecutar con Docker

## Estado real de Compose

Cada proyecto tiene su propio `docker-compose.yml`:

- `book-catalog-service/docker-compose.yml`: incluye PostgreSQL y catalogo.
- `book-intelligence-service/docker-compose.yml`: incluye solo inteligencia.
- `frontend/docker-compose.yml`: incluye solo frontend.

No existe todavia un `docker-compose.yml` raiz que levante toda la plataforma en una sola red. **Siguiente mejora sugerida:** crear un Compose integrado en la raiz.

## Catalogo + PostgreSQL

```bash
cd book-catalog-service
docker compose up --build
```

Servicios:

- `postgres`: `5432`
- `book-catalog-service`: `8080`

## Inteligencia

```bash
cd book-intelligence-service
docker compose up --build
```

Por defecto:

```bash
BOOK_CATALOG_SERVICE_URL=http://book-catalog-service:8080
OLLAMA_BASE_URL=http://host.docker.internal:11434
```

Para usarlo con el catalogo levantado fuera de la misma red Docker, ajustar:

```bash
BOOK_CATALOG_SERVICE_URL=http://host.docker.internal:8080 docker compose up --build
```

En Linux, el Compose incluye:

```yaml
extra_hosts:
  - "host.docker.internal:host-gateway"
```

## Frontend

```bash
cd frontend
NEXT_PUBLIC_CATALOG_API=http://host.docker.internal:8080 \
NEXT_PUBLIC_INTELLIGENCE_API=http://host.docker.internal:8081 \
docker compose up --build
```

Abrir:

```text
http://localhost:3000
```

## Imagenes individuales

Catalogo:

```bash
cd book-catalog-service
docker build -t book-catalog-service .
```

Inteligencia:

```bash
cd book-intelligence-service
docker build -t book-intelligence-service .
```

Frontend:

```bash
cd frontend
docker build -t book-library-frontend .
```

## Compose integrado sugerido

Pendiente en el repo. Un Compose raiz deberia:

- Crear una unica red.
- Levantar PostgreSQL.
- Levantar `book-catalog-service` con `SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/book_catalog`.
- Levantar `book-intelligence-service` con `BOOK_CATALOG_SERVICE_URL=http://book-catalog-service:8080`.
- Levantar frontend con `NEXT_PUBLIC_CATALOG_API` y `NEXT_PUBLIC_INTELLIGENCE_API`.
- Inyectar `OPENAI_API_KEY` para AI SDK si se usa chat.

## Dockerfiles

Todos usan multi-stage builds y runtime no root:

- Backends: Maven + Java 21, runtime `eclipse-temurin:21-jre-alpine`.
- Frontend: Node 22, standalone output de Next.js, usuario `nextjs`.
