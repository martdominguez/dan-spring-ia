# ChatClient y modelos

## Objetivo

Explicar que es un `ChatClient`, que es un modelo de chat y como se usa en el servicio.

## Explicacion conceptual

Un modelo de chat recibe mensajes y genera texto. Normalmente se separa un mensaje de sistema, que define rol y reglas, y un mensaje de usuario, que contiene la tarea y los datos. `ChatClient` es la abstraccion de Spring AI para construir esa interaccion.

Un modelo de embeddings es distinto: no genera texto conversacional. Convierte texto en vectores numericos para comparacion semantica.

## Como se aplica en este proyecto

`StructuredAiClient` recibe un system prompt y un user prompt. Luego agrega una instruccion importante: devolver solo JSON valido sin Markdown. Si no hay builder disponible o falla el parseo, retorna `Optional.empty`.

```java
String content = builder.build()
    .prompt()
    .system(system)
    .user(user + "\nReturn only valid JSON. Do not wrap it in Markdown.")
    .call()
    .content();
```

`TagGenerationService` y `SummaryGenerationService` consumen este cliente y definen prompts especificos.

## Diagrama

```mermaid
sequenceDiagram
    participant S as Servicio
    participant C as StructuredAiClient
    participant M as Modelo de chat
    S->>C: system + user
    C->>M: prompt
    M-->>C: texto
    C->>C: extraer JSON y parsear
    C-->>S: Optional<Map>
```

## Buenas practicas

- Mantener prompts cerca del caso de uso.
- Usar system prompts breves y especificos.
- Limitar texto extraido para controlar costo y latencia.
- Disenar fallback deterministico.

## Errores comunes

- Pedir respuestas largas cuando solo se necesita JSON.
- No manejar `Optional.empty`.
- Suponer que todos los modelos respetan exactamente el formato.

## Preguntas de repaso

1. Que diferencia hay entre chat model y embedding model?
2. Por que `StructuredAiClient` no lanza excepcion al fallar?
3. Que ventaja tiene centralizar el parseo JSON?

## Ejercicios sugeridos

1. Modificar el prompt de tags para limitar a 5 tags.
2. Simular una respuesta no JSON y observar el fallback.
