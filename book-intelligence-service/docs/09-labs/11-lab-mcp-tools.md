# Lab 11: Exponer y probar MCP tools

## Objetivo

Revisar las tools MCP disponibles y preparar una prueba manual.

## Requisitos previos

- Servicio ejecutandose.
- Cliente MCP compatible.
- Catalogo levantado para tools que consultan libros.

## Comandos

No hay un comando unico porque depende del cliente MCP usado. Desde el lado del backend, levantar:

```bash
cd book-intelligence-service
./mvnw spring-boot:run
```

Tools a probar:

```text
searchBooks
findBookByIsbn
recommendBooks
generateReadingPlan
suggestTags
summarizeBookMetadata
```

## Que observar

Cada tool debe delegar en la misma capa de servicios que REST y devolver DTOs estructurados.

## Preguntas para reflexionar

1. Que tools son de solo lectura?
2. Que tools dependen de IA?

## Posibles errores

- Cliente MCP no puede descubrir el servidor.
- Catalogo apagado.
- Parametros poco descriptivos.

## Extensiones opcionales

- Agregar descripciones mas detalladas a las tools.
- Disenar una tool nueva sin efectos secundarios.
