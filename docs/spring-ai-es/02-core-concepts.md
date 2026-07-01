# Módulo 02 — Conceptos centrales de IA en Spring AI

> Modelos · Prompts · Tokens · Embeddings · Salida estructurada

## 1. Tipos de modelos

Spring AI normaliza el acceso a varias familias de modelos:

| Tipo | Entrada | Salida | Uso típico |
|------|---------|--------|------------|
| Chat | Mensajes | Texto o estructura | Conversación, Q&A, generación |
| Embedding | Texto | Vector numérico | Búsqueda semántica, RAG |
| Imagen | Texto o imagen | Imagen | Generación o edición visual |
| Audio transcripción | Audio | Texto | Speech-to-text |
| Audio síntesis | Texto | Audio | Text-to-speech |
| Moderación | Texto/imagen | Señales de seguridad | Filtros y políticas |

La ventaja de Spring AI es que el código de aplicación habla con interfaces estables y no con APIs propietarias directamente.

## 2. Prompts y mensajes

Un **prompt** es la entrada enviada al modelo. En chat, el prompt suele estar compuesto por mensajes con roles:

| Rol | Propósito |
|-----|-----------|
| System | Define comportamiento, límites y estilo |
| User | Solicitud del usuario |
| Assistant | Respuestas previas del modelo |
| Tool | Resultado de herramientas llamadas por el modelo |

Ejemplo:

```java
String answer = chatClient.prompt()
    .system("Respond with concise technical explanations.")
    .user("Explain what an embedding is.")
    .call()
    .content();
```

## 3. Tokens y ventana de contexto

Los modelos procesan texto como **tokens**, no como caracteres o palabras exactas. Un token puede ser una palabra corta, parte de una palabra, puntuación o símbolo.

La **ventana de contexto** es la cantidad máxima de tokens que el modelo puede considerar en una llamada. Incluye prompt, historial, contexto recuperado, resultados de tools y respuesta generada.

Buenas prácticas:

- Mantener instrucciones de sistema breves y específicas.
- Resumir o recortar historial conversacional.
- Recuperar solo documentos relevantes en RAG.
- Medir tokens en pruebas realistas.

## 4. Temperatura y opciones de generación

Las opciones de generación controlan el comportamiento del modelo:

| Opción | Efecto |
|--------|--------|
| `temperature` | Mayor valor implica más variación |
| `topP` | Limita la distribución acumulada de tokens candidatos |
| `maxTokens` | Acota la longitud de la respuesta |
| `stopSequences` | Detiene generación ante secuencias específicas |

```yaml
spring:
  ai:
    ollama:
      chat:
        options:
          model: llama3.2
          temperature: 0.2
```

## 5. Embeddings

Un **embedding** representa texto como un vector de números. Textos semánticamente parecidos quedan cerca en el espacio vectorial.

```java
EmbeddingResponse response = embeddingModel.embedForResponse(List.of(
    "Spring AI integrates LLMs with Spring Boot"
));

float[] vector = response.getResult().getOutput();
```

Los embeddings son la base de:

- Búsqueda semántica.
- RAG.
- Clustering de documentos.
- Recomendación por similitud.
- Detección de duplicados conceptuales.

## 6. Vector stores

Un **VectorStore** guarda embeddings junto con contenido y metadata. Luego permite buscar documentos cercanos a una consulta.

```java
List<Document> results = vectorStore.similaritySearch(
    SearchRequest.builder()
        .query("How does RAG work?")
        .topK(5)
        .build()
);
```

Spring AI soporta PGvector, Redis, Chroma, Pinecone, Weaviate, Milvus, Neo4j y otros.

## 7. Salida estructurada

Los LLMs generan texto, pero muchas aplicaciones necesitan objetos tipados. Spring AI permite mapear respuestas a records o POJOs:

```java
record Sentiment(String label, double confidence) {}

Sentiment sentiment = chatClient.prompt()
    .user("Analyze sentiment: I really like this API")
    .call()
    .entity(Sentiment.class);
```

Esto reduce parsing manual y mejora la integración con código Java.

## 8. Técnicas frecuentes

| Técnica | Cuándo usarla |
|---------|---------------|
| Prompt engineering | Ajustar comportamiento sin cambiar modelo |
| RAG | Responder con datos propios o actualizados |
| Tool calling | Consultar APIs o ejecutar acciones |
| Fine-tuning | Adaptar estilo o tarea repetitiva con muchos ejemplos |
| Guardrails | Validar entrada/salida y reducir riesgos |
| Evaluación | Medir calidad, factualidad y regresiones |

## 9. Ideas clave

- Los tokens son la unidad operativa de los modelos.
- Los embeddings convierten significado en vectores comparables.
- RAG evita meter todo el conocimiento en el prompt.
- La salida estructurada conecta LLMs con código tipado.
- Spring AI da interfaces consistentes para proveedores heterogéneos.

---

**Siguiente:** [Módulo 03 — Primeros pasos →](03-getting-started.md)
