# Módulo 08 — Retrieval Augmented Generation (RAG)

> Documentos · chunking · recuperación · contexto · respuestas con fuentes

## 1. Qué es RAG

**Retrieval Augmented Generation** combina búsqueda de información con generación de texto. En lugar de confiar solo en el conocimiento interno del modelo, la aplicación recupera documentos relevantes y los incluye como contexto.

Flujo básico:

```text
Pregunta del usuario
    -> embedding de la pregunta
    -> búsqueda por similitud en VectorStore
    -> documentos relevantes
    -> prompt con contexto
    -> respuesta generada
```

## 2. Cuándo usar RAG

Usar RAG cuando:

- Las respuestas dependen de documentación privada.
- El conocimiento cambia con frecuencia.
- Se necesitan fuentes citables.
- No conviene entrenar o afinar un modelo.
- Se quiere separar conocimiento de lógica de aplicación.

## 3. Pipeline ETL

Spring AI modela la ingesta con tres tipos:

| Etapa | Responsabilidad |
|-------|-----------------|
| `DocumentReader` | Leer PDF, texto, Markdown, URLs u otras fuentes |
| `DocumentTransformer` | Limpiar, dividir o enriquecer documentos |
| `DocumentWriter` | Guardar documentos en un destino, como `VectorStore` |

## 4. Lectura de documentos

```java
Resource resource = new ClassPathResource("docs/reference.md");
TextReader reader = new TextReader(resource);

List<Document> documents = reader.get();
```

## 5. Chunking

Los documentos grandes deben dividirse en fragmentos:

```java
TokenTextSplitter splitter = new TokenTextSplitter();
List<Document> chunks = splitter.apply(documents);
```

Un buen chunk:

- Tiene tamaño suficiente para contener una idea completa.
- No excede demasiado la ventana de contexto.
- Conserva metadata de fuente.
- Puede usar overlap para no cortar ideas importantes.

## 6. Carga en `VectorStore`

```java
vectorStore.add(chunks);
```

Cada chunk se convierte en embedding y se guarda con contenido y metadata.

## 7. Consulta manual

```java
List<Document> docs = vectorStore.similaritySearch(
    SearchRequest.builder()
        .query("How does Spring AI configure ChatClient?")
        .topK(4)
        .build()
);
```

Luego se arma un prompt con los documentos recuperados.

## 8. `QuestionAnswerAdvisor`

Spring AI incluye advisors para RAG:

```java
ChatClient chatClient = builder
    .defaultAdvisors(
        QuestionAnswerAdvisor.builder(vectorStore)
            .searchRequest(SearchRequest.builder().topK(5).build())
            .build()
    )
    .build();
```

Uso:

```java
String answer = chatClient.prompt()
    .user("What is the purpose of ChatClient?")
    .call()
    .content();
```

El advisor recupera contexto y lo inserta en el prompt.

## 9. Respuestas con fuentes

Para aplicaciones serias, pedir citas o referencias:

```text
Answer using only the provided context.
Include the source filename for each factual claim when available.
If the context is insufficient, say that the information is not available.
```

Esto reduce alucinaciones y mejora auditabilidad.

## 10. Errores comunes

| Error | Efecto | Mejora |
|------|--------|--------|
| Chunks demasiado grandes | Contexto ruidoso | Ajustar splitter |
| Chunks demasiado pequeños | Pérdida de sentido | Aumentar tamaño u overlap |
| Sin metadata | Fuentes invisibles | Guardar `source`, `page`, `section` |
| `topK` alto | Prompt largo y caro | Evaluar precisión |
| Modelo de embeddings distinto | Recuperación pobre | Reindexar |

## 11. Práctica opcional

Indexar un conjunto de documentos Markdown técnicos y exponer un endpoint:

```http
POST /rag/ask
{
  "question": "How do advisors work in Spring AI?"
}
```

La respuesta debería incluir contenido y fuente.

---

**Siguiente:** [Módulo 09 — Tool Calling →](09-tool-calling.md)
