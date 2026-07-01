# Lab 08: Realizar busqueda semantica

## Objetivo

Buscar libros del catalogo usando lenguaje natural.

## Requisitos previos

- `book-catalog-service` con libros cargados.
- `book-intelligence-service` configurado con `BOOK_CATALOG_SERVICE_URL`.

## Comandos

```bash
curl -X POST http://localhost:8081/api/ai/semantic-search \
  -H "Content-Type: application/json" \
  -d '{"query":"quiero aprender microservicios con Java y Spring"}' | jq
```

## Que observar

La respuesta contiene `matches`, cada uno con `book`, `relevanceScore` y `explanation`.

## Preguntas para reflexionar

1. Los primeros resultados tienen sentido?
2. Cambia el ranking con Ollama activo?

## Posibles errores

- Catalogo caido.
- Catalogo vacio.
- Embedding model no disponible y fallback hash activo.

## Extensiones opcionales

- Agregar categorias/tags a libros y repetir la busqueda.
- Medir tiempo con muchos libros.
