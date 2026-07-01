# Lab 09: Generar recomendaciones

## Objetivo

Obtener recomendaciones desde libros existentes en el catalogo.

## Requisitos previos

- Catalogo con varios libros.
- Servicio de inteligencia ejecutandose.

## Comandos

```bash
curl -X POST http://localhost:8081/api/ai/recommendations \
  -H "Content-Type: application/json" \
  -d '{"prompt":"Necesito libros para pasar de Spring Boot basico a microservicios"}' | jq
```

## Que observar

El servicio devuelve `recommendations` y `suggestedReadingOrder`. Las recomendaciones salen de la busqueda semantica, no de libros inventados.

## Preguntas para reflexionar

1. Que campos del catalogo influyen en la recomendacion?
2. Que faltaria para justificar mejor cada libro?

## Posibles errores

- Catalogo sin libros relevantes.
- Scores bajos por metadata pobre.

## Extensiones opcionales

- Agregar rating al criterio de orden.
- Generar explicaciones con RAG como evolucion.
