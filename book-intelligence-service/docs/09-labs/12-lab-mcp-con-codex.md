# Lab 12: Conectar Codex como cliente MCP

## Objetivo

Conectar un cliente tipo Codex al servidor MCP para consultar capacidades del backend.

## Requisitos previos

- `book-intelligence-service` ejecutandose.
- Cliente Codex con soporte MCP disponible en el entorno.
- Catalogo con datos de prueba.

## Comandos

Levantar servicios:

```bash
cd book-catalog-service
./mvnw spring-boot:run
```

```bash
cd ../book-intelligence-service
BOOK_CATALOG_SERVICE_URL=http://localhost:8080 ./mvnw spring-boot:run
```

Luego configurar Codex para apuntar al servidor MCP expuesto por Spring AI segun el mecanismo de configuracion de la version instalada.

## Que observar

Codex deberia poder descubrir tools como `searchBooks` y usarlas para responder preguntas sobre libros del catalogo.

## Preguntas para reflexionar

1. Que diferencia hay entre pedirle a Codex una respuesta general y darle tools del catalogo?
2. Como se evita que recomiende libros inexistentes?

## Posibles errores

- Backend no levantado.
- URL MCP mal configurada.
- Tool invocada con parametros vacios.
- Catalogo sin datos.

## Extensiones opcionales

- Crear una conversacion donde Codex use `searchBooks` y luego `generateReadingPlan`.
- Documentar la configuracion exacta usada por el curso.
