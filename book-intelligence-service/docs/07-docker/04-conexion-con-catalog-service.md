# Conexion con book-catalog-service

## Objetivo

Explicar como configurar la URL del catalogo segun el ambiente.

## Explicacion conceptual

Cuando dos servicios corren en la misma red Docker, pueden resolverse por nombre de servicio. Cuando uno corre local y otro en Docker, hay que usar el host adecuado. En Kubernetes, la URL suele apuntar a un Service DNS interno.

## Como se aplica en este proyecto

Variable clave:

```bash
BOOK_CATALOG_SERVICE_URL=http://book-catalog-service:8080
```

Para ejecucion local fuera de Docker:

```bash
BOOK_CATALOG_SERVICE_URL=http://localhost:8080
```

Para contenedor llamando a catalogo local del host:

```bash
BOOK_CATALOG_SERVICE_URL=http://host.docker.internal:8080
```

## Diagrama

```mermaid
flowchart TD
    LOCAL[App local] --> LCAT[localhost:8080]
    DOCKER[App en Docker] --> DCAT[book-catalog-service:8080]
    DOCKERHOST[Docker a host] --> HOST[host.docker.internal:8080]
```

## Buenas practicas

- No hardcodear URLs en codigo.
- Usar timeouts y errores `BAD_GATEWAY`.
- Probar escenarios con catalogo caido.
- Mantener contratos REST estables.

## Errores comunes

- Configurar `localhost` dentro de Docker esperando llegar a otro servicio.
- Olvidar publicar el puerto del catalogo.
- No compartir red entre Compose de servicios distintos.

## Preguntas de repaso

1. Que URL usarias si ambos servicios corren localmente?
2. Que URL usarias si ambos corren en la misma red Docker?
3. Como se modelaria esto en Kubernetes?

## Ejercicios sugeridos

1. Ejecutar semantic search con el catalogo apagado.
2. Crear un Compose raiz que levante ambos servicios.
