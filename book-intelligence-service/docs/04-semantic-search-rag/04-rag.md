# RAG: Retrieval-Augmented Generation

## Objetivo

Comprender el patron RAG y como aplicarlo sin permitir que el modelo invente libros.

## Explicacion conceptual

RAG combina recuperacion de contexto con generacion. Primero se buscan documentos relevantes; despues se entrega ese contexto al modelo para redactar una respuesta. Esto evita enviar todo el catalogo y reduce alucinaciones.

No alcanza con "preguntarle al LLM". Para responder sobre una biblioteca personal, el modelo debe recibir solo libros existentes y se le debe pedir que no agregue otros.

## Como se aplica en este proyecto

La implementacion actual tiene la parte de retrieval: `SemanticSearchService` recupera libros relevantes. Las recomendaciones y reading plans usan esos resultados sin invocar un LLM generativo para decidir libros. Un RAG completo seria una siguiente evolucion: pasar los `BookMatch` a `StructuredAiClient` para generar explicaciones mas ricas, manteniendo IDs y titulos del catalogo.

```mermaid
flowchart TD
    Q[Pregunta] --> RET[SemanticSearchService]
    RET --> CTX[Libros recuperados]
    CTX --> GEN[LLM redacta respuesta]
    GEN --> CHECK[Validar que use solo IDs recuperados]
```

## Buenas practicas

- Recuperar pocos documentos relevantes.
- Incluir IDs del catalogo en el contexto.
- Pedir al modelo que cite solo libros dados.
- Validar que la salida no contenga IDs desconocidos.
- Separar conocimiento general de catalogo personal.

## Errores comunes

- Enviar todo el catalogo al modelo.
- No verificar que los libros recomendados existan.
- Confundir resumen general del tema con respuesta basada en catalogo.
- Usar RAG para ocultar falta de datos.

## Preguntas de repaso

1. Que parte de RAG ya existe en el proyecto?
2. Por que no conviene enviar todo al LLM?
3. Como se podria validar que no invente libros?

## Ejercicios sugeridos

1. Disenar un JSON schema para una respuesta RAG validable.
2. Implementar como roadmap una explicacion generada desde `BookMatch`.
