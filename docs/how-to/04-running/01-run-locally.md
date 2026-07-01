# 04.01 - Ejecutar localmente

## 1. Levantar PostgreSQL

El catalogo necesita PostgreSQL. La forma mas simple es usar el Compose del catalogo solo para la base:

```bash
cd book-catalog-service
docker compose up -d postgres
```

Verificar:

```bash
docker ps
```

PostgreSQL queda en:

- host: `localhost`
- puerto: `5432`
- db: `book_catalog`
- user: `book_catalog`
- password: `book_catalog`

## 2. Ejecutar book-catalog-service

```bash
cd book-catalog-service
./mvnw spring-boot:run
```

Verificar:

```bash
curl http://localhost:8080/actuator/health
```

Swagger:

```text
http://localhost:8080/swagger-ui.html
```

## 3. Configurar Ollama opcional

```bash
ollama pull qwen3:4b
ollama pull nomic-embed-text
ollama serve
```

Si Ollama no esta disponible, el servicio de inteligencia conserva algunos fallbacks educativos, pero las respuestas generativas reales dependen del modelo.

## 4. Ejecutar book-intelligence-service

En otra terminal:

```bash
cd book-intelligence-service
BOOK_CATALOG_SERVICE_URL=http://localhost:8080 \
OLLAMA_BASE_URL=http://localhost:11434 \
./mvnw spring-boot:run
```

Verificar:

```bash
curl http://localhost:8081/api/health
```

Swagger:

```text
http://localhost:8081/swagger-ui.html
```

## 5. Ejecutar frontend

Requiere Node 22+.

```bash
cd frontend
cp .env.example .env.local
npm install
npm run dev
```

Contenido recomendado de `.env.local`:

```bash
NEXT_PUBLIC_CATALOG_API=http://localhost:8080
NEXT_PUBLIC_INTELLIGENCE_API=http://localhost:8081
OPENAI_API_KEY=
AI_ASSISTANT_MODEL=gpt-4.1-mini
```

Abrir:

```text
http://localhost:3000
```

## 6. Probar rapido

1. Abrir `http://localhost:8080/swagger-ui.html`.
2. Crear una categoria, tag, autor y editorial.
3. Abrir `http://localhost:3000/books/new`.
4. Crear un libro.
5. Probar `/import` con PDF/EPUB.
6. Probar `/assistant` si `OPENAI_API_KEY` esta configurado.

## Notas

- Si el chat AI SDK no tiene `OPENAI_API_KEY`, la route `/api/chat` fallara al llamar al provider.
- `book-intelligence-service` por defecto busca el catalogo en `http://book-catalog-service:8080`, por eso localmente conviene sobrescribir `BOOK_CATALOG_SERVICE_URL=http://localhost:8080`.
