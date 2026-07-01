# Docker Compose

## Objetivo

Entender como Compose simplifica la ejecucion local del servicio con variables de entorno.

## Explicacion conceptual

Docker Compose define servicios, puertos, variables y redes en un archivo declarativo. Es ideal para desarrollo local porque evita comandos largos y documenta dependencias operativas.

## Como se aplica en este proyecto

`docker-compose.yml` define `book-intelligence-service`, construye la imagen local, expone `8081:8081` y configura variables como:

- `BOOK_CATALOG_SERVICE_URL`.
- `OLLAMA_BASE_URL`.
- `OLLAMA_CHAT_MODEL`.
- `OLLAMA_EMBEDDING_MODEL`.
- `AI_PROVIDER`.
- `OPENAI_API_KEY`.

Tambien agrega:

```yaml
extra_hosts:
  - "host.docker.internal:host-gateway"
```

Esto ayuda en Linux para alcanzar servicios del host.

## Buenas practicas

- Usar defaults con posibilidad de override por entorno.
- Mantener Compose de desarrollo separado de produccion.
- Compartir red con `book-catalog-service` cuando ambos corren en Docker.
- Verificar health antes de probar flows complejos.

## Errores comunes

- Usar `localhost` para conectarse a otro contenedor.
- Olvidar levantar el catalogo.
- Confundir puerto interno con puerto publicado.

## Preguntas de repaso

1. Que variables define Compose?
2. Por que `book-catalog-service:8080` funciona en una red Docker?
3. Para que sirve `extra_hosts`?

## Ejercicios sugeridos

1. Ejecutar `docker compose up --build`.
2. Cambiar `OLLAMA_CHAT_MODEL` desde el entorno.
