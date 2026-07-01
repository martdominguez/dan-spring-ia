# Lab 07: Generar tags con IA

## Objetivo

Enviar metadata de un libro y obtener tags normalizados.

## Requisitos previos

- Servicio ejecutandose.
- Ollama activo para probar IA real; si no, se observara fallback.

## Comandos

```bash
curl -X POST http://localhost:8081/api/ai/tags \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Spring Boot in Action",
    "authors": ["Craig Walls"],
    "categories": ["Java", "Backend"],
    "description": "A practical book about building Spring Boot applications."
  }' | jq
```

## Que observar

La respuesta incluye `suggestedTags` y `explanation`. Los tags deberian estar normalizados en lowercase kebab-case.

## Preguntas para reflexionar

1. Que cambia si Ollama esta apagado?
2. Que tags son demasiado genericos?

## Posibles errores

- JSON invalido.
- Modelo responde texto no parseable.
- Tags duplicados o demasiado amplios.

## Extensiones opcionales

- Cambiar categorias y comparar salida.
- Agregar validacion de maximo de tags.
