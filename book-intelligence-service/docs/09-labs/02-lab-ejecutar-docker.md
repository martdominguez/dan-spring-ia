# Lab 02: Ejecutar con Docker

## Objetivo

Construir y ejecutar el servicio con Docker Compose.

## Requisitos previos

- Docker instalado.
- Ollama opcionalmente corriendo en el host.

## Comandos

```bash
cd book-intelligence-service
docker compose up --build
```

Verificar:

```bash
curl http://localhost:8081/api/health
```

## Que observar

La imagen se construye con multi-stage. El contenedor publica el puerto `8081` y usa `host.docker.internal` para Ollama.

## Preguntas para reflexionar

1. Por que el Dockerfile no copia `target/*.jar` local?
2. Que cambia si el catalogo corre en otro contenedor?

## Posibles errores

- Docker no puede resolver `host.docker.internal` en Linux sin `extra_hosts`.
- El catalogo no esta en la misma red.
- Ollama no tiene modelos descargados.

## Extensiones opcionales

- Crear un Compose raiz que levante catalogo e inteligencia.
- Inspeccionar capas con `docker history`.
