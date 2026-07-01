# 04.03 - Variables de entorno

## Tabla consolidada

| Variable | Proyecto | Requerida | Default verificado | Descripcion | Ejemplo |
|---|---|---:|---|---|---|
| `SERVER_PORT` | catalog | No | `8080` | Puerto HTTP del catalogo. | `8080` |
| `SPRING_DATASOURCE_URL` | catalog | No local / Si prod | `jdbc:postgresql://localhost:5432/book_catalog` | JDBC PostgreSQL. | `jdbc:postgresql://postgres:5432/book_catalog` |
| `SPRING_DATASOURCE_USERNAME` | catalog | No | `book_catalog` | Usuario DB. | `book_catalog` |
| `SPRING_DATASOURCE_PASSWORD` | catalog | No | `book_catalog` | Password DB. | `book_catalog` |
| `POSTGRES_DB` | catalog compose | Si en compose | `book_catalog` | DB creada por imagen PostgreSQL. | `book_catalog` |
| `POSTGRES_USER` | catalog compose | Si en compose | `book_catalog` | Usuario PostgreSQL. | `book_catalog` |
| `POSTGRES_PASSWORD` | catalog compose | Si en compose | `book_catalog` | Password PostgreSQL. | `book_catalog` |
| `SERVER_PORT` | intelligence | No | `8081` | Puerto HTTP de inteligencia. | `8081` |
| `MAX_UPLOAD_SIZE` | intelligence | No | `20MB` | Limite multipart. | `20MB` |
| `BOOK_CATALOG_SERVICE_URL` | intelligence | No, pero debe ajustarse local | `http://book-catalog-service:8080` | Base URL del catalogo. | `http://localhost:8080` |
| `AI_PROVIDER` | intelligence | No | `ollama` | Propiedad propia informativa/estrategica. | `ollama` |
| `OLLAMA_BASE_URL` | intelligence | No | `http://host.docker.internal:11434` | URL Ollama. | `http://localhost:11434` |
| `OLLAMA_ENABLED` | intelligence | No | `true` | Activa chat/embedding Ollama. | `true` |
| `OLLAMA_CHAT_MODEL` | intelligence | No | `qwen3:4b` | Modelo chat Ollama. | `qwen3:4b` |
| `OLLAMA_EMBEDDING_MODEL` | intelligence | No | `nomic-embed-text` | Modelo embeddings Ollama. | `nomic-embed-text` |
| `OPENAI_API_KEY` | intelligence | No por default | vacio | API key si se activa OpenAI en Spring AI. | `sk-...` |
| `OPENAI_ENABLED` | intelligence | No | `false` | Activa autoconfig OpenAI si se ajustan exclusiones. | `true` |
| `OPENAI_CHAT_MODEL` | intelligence | No | `gpt-4.1-mini` | Modelo chat OpenAI Spring AI. | `gpt-4.1-mini` |
| `OPENAI_EMBEDDING_MODEL` | intelligence | No | `text-embedding-3-small` | Modelo embeddings OpenAI Spring AI. | `text-embedding-3-small` |
| `SPRING_AUTOCONFIGURE_EXCLUDE` | intelligence | No | lista de autoconfig OpenAI excluidas | Evita requerir API key OpenAI al arrancar. | vacio para habilitar todo |
| `NEXT_PUBLIC_CATALOG_API` | frontend | No, pero necesario fuera default | `http://localhost:8080` | Base URL catalogo usada por Next.js. | `http://localhost:8080` |
| `NEXT_PUBLIC_INTELLIGENCE_API` | frontend | No, pero necesario fuera default | `http://localhost:8081` | Base URL inteligencia usada por Next.js. | `http://localhost:8081` |
| `OPENAI_API_KEY` | frontend `/api/chat` | Si para chat | no definido | API key usada por `@ai-sdk/openai`. | `sk-...` |
| `AI_ASSISTANT_MODEL` | frontend `/api/chat` | No | `gpt-4.1-mini` | Modelo del chat AI SDK. | `gpt-4.1-mini` |
| `PORT` | frontend runtime Docker | No | `3000` | Puerto del standalone server. | `3000` |
| `NODE_ENV` | frontend Docker | No | `production` | Runtime Next.js. | `production` |

## Notas importantes

- Las variables `NEXT_PUBLIC_*` se usan en codigo Next.js. En esta implementacion tambien se leen desde Server Components/Actions.
- `OPENAI_API_KEY` aparece en dos contextos distintos:
  - `book-intelligence-service`: para Spring AI OpenAI, deshabilitado por defecto.
  - `frontend`: para el chat AI SDK con `@ai-sdk/openai`.
- En Docker, `host.docker.internal` requiere soporte del entorno. En Linux, `book-intelligence-service/docker-compose.yml` agrega `host-gateway`.
