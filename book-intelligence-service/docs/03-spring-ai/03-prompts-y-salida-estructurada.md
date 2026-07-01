# Prompts y salida estructurada

## Objetivo

Aprender a pedir respuestas validables a un modelo y a disenar fallbacks seguros.

## Explicacion conceptual

Un prompt no es solo una pregunta: es una especificacion de tarea. En aplicaciones backend, una respuesta libre suele ser dificil de consumir. Pedir JSON validable permite convertir la salida en DTOs, validar campos y responder de forma consistente.

La salida estructurada no elimina el riesgo. El modelo puede envolver JSON en Markdown, omitir campos, devolver listas donde se esperaba string o inventar informacion. Por eso el backend debe parsear defensivamente.

## Como se aplica en este proyecto

`TagGenerationService` pide:

```json
{"suggestedTags":["tag"],"explanation":"short reason"}
```

`SummaryGenerationService` pide:

```json
{"shortSummary":"...","keyTopics":["..."],"difficultyLevel":"beginner|intermediate|advanced|unknown","recommendedAudience":"..."}
```

Ambos servicios tienen fallback si la IA no esta disponible. Tags se generan desde categorias y palabras del titulo; summary usa descripcion o un mensaje explicito.

## Diagrama

```mermaid
flowchart TD
    PROMPT[Prompt especifico] --> MODEL[Modelo]
    MODEL --> RAW[Texto]
    RAW --> PARSE[Parseo JSON]
    PARSE -->|ok| DTO[Respuesta DTO]
    PARSE -->|falla| FALLBACK[Fallback deterministico]
```

## Buenas practicas

- Especificar schema en el prompt.
- Pedir "solo JSON" y no Markdown.
- Validar tipos y valores permitidos.
- Disenar respuestas de fallback transparentes.
- Evitar que el modelo invente datos no provistos.

## Errores comunes

- Usar prompts ambiguos como "mejora este libro".
- Depender de orden exacto de campos JSON.
- No limitar `extractedText`.
- No testear fallbacks.

## Preguntas de repaso

1. Por que JSON ayuda en un backend?
2. Que riesgos quedan aunque se pida JSON?
3. Que fallback existe para tags?

## Ejercicios sugeridos

1. Agregar validacion de dificultad permitida.
2. Escribir un test para una respuesta JSON incompleta.
