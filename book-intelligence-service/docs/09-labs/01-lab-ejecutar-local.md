# Lab 01: Ejecutar el servicio localmente

## Objetivo

Levantar `book-intelligence-service` desde Maven y verificar que responde.

## Requisitos previos

- Java 21.
- Maven wrapper disponible.
- `book-catalog-service` levantado si se probaran endpoints que consultan catalogo.

## Comandos

```bash
cd book-intelligence-service
BOOK_CATALOG_SERVICE_URL=http://localhost:8080 \
OLLAMA_BASE_URL=http://localhost:11434 \
./mvnw spring-boot:run
```

En otra terminal:

```bash
curl http://localhost:8081/api/health
```

## Que observar

El servicio debe iniciar en el puerto `8081`. Swagger queda en `http://localhost:8081/swagger-ui.html`.

## Preguntas para reflexionar

1. Que endpoints funcionan sin catalogo?
2. Que endpoints fallan si Ollama no esta activo?

## Posibles errores

- Java incorrecto.
- Puerto `8081` ocupado.
- `BOOK_CATALOG_SERVICE_URL` apuntando a Docker cuando se ejecuta local.

## Extensiones opcionales

- Cambiar `SERVER_PORT`.
- Ejecutar `./mvnw test`.
