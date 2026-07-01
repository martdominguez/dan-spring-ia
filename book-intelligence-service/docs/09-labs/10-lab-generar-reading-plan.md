# Lab 10: Generar un reading plan

## Objetivo

Crear un plan de lectura semanal usando libros del catalogo.

## Requisitos previos

- Catalogo con libros de varias categorias.
- Servicio ejecutandose.

## Comandos

```bash
curl -X POST http://localhost:8081/api/ai/reading-plan \
  -H "Content-Type: application/json" \
  -d '{
    "learningGoal": "Aprender arquitectura de microservicios con Spring",
    "availableTime": "4 horas por semana",
    "currentKnowledgeLevel": "intermediate",
    "preferredCategories": ["Java", "Spring", "Architecture"]
  }' | jq
```

## Que observar

La respuesta contiene `steps` y `weeklyPlan`. Cada paso referencia un libro del catalogo.

## Preguntas para reflexionar

1. El orden semanal refleja dificultad real o similitud?
2. Que datos agregarias para un plan mas pedagogico?

## Posibles errores

- Preferencias demasiado restrictivas.
- Catalogo con descripciones pobres.

## Extensiones opcionales

- Agregar campo de dificultad al catalogo como roadmap.
- Pedir al modelo una justificacion validada por IDs.
