# Módulo 07 — Embeddings y bases de datos vectoriales

> Embeddings · similitud · VectorStore · metadata · PGvector

## 1. Qué es un embedding

Un **embedding** es una representación vectorial de texto, imagen u otro dato. La idea central es que elementos con significado parecido queden cerca en el espacio vectorial.

Ejemplo conceptual:

```text
"Spring Boot auto-configuration"  -> [0.12, -0.44, ...]
"Spring creates beans automatically" -> [0.10, -0.39, ...]
"PostgreSQL index tuning" -> [-0.71, 0.08, ...]
```

## 2. Dimensionalidad

Cada modelo de embeddings produce vectores de una dimensión fija. Esa dimensión depende del modelo y debe ser compatible con la base vectorial.

| Modelo | Uso | Nota |
|--------|-----|------|
| `nomic-embed-text` | Local con Ollama | Práctico para desarrollo |
| OpenAI embeddings | Cloud | Buena calidad y rendimiento |
| Azure OpenAI embeddings | Cloud enterprise | Integración Azure |

## 3. Métricas de similitud

| Métrica | Descripción | Uso típico |
|---------|-------------|-----------|
| Cosine similarity | Compara dirección de vectores | Texto semántico |
| Dot product | Producto escalar | Modelos normalizados |
| Euclidean distance | Distancia geométrica | Casos numéricos específicos |

La métrica debe elegirse según el modelo y el vector store.

## 4. API `EmbeddingModel`

```java
EmbeddingResponse response = embeddingModel.embedForResponse(List.of(
    "Spring AI provides a portable API for vector stores"
));

float[] vector = response.getResult().getOutput();
```

Para uso de aplicación, normalmente no se invoca directamente: `VectorStore` genera embeddings al insertar documentos.

## 5. Documentos

Spring AI representa contenido recuperable con `Document`:

```java
Document document = new Document(
    "Spring AI supports PGvector as a vector database.",
    Map.of("source", "reference", "topic", "vector-store")
);
```

La metadata permite filtrar resultados y citar fuentes.

## 6. `VectorStore`

```java
vectorStore.add(List.of(document));

List<Document> results = vectorStore.similaritySearch(
    SearchRequest.builder()
        .query("Which vector database works with PostgreSQL?")
        .topK(3)
        .build()
);
```

## 7. Filtros de metadata

```java
SearchRequest request = SearchRequest.builder()
    .query("chat memory repositories")
    .topK(5)
    .filterExpression("topic == 'memory'")
    .build();
```

Los filtros reducen ruido y permiten separar dominios, versiones o fuentes.

## 8. PGvector

PGvector agrega soporte vectorial a PostgreSQL. Es una opción sólida cuando la aplicación ya usa PostgreSQL.

```yaml
services:
  postgres:
    image: pgvector/pgvector:pg17
    environment:
      POSTGRES_DB: springai
      POSTGRES_USER: springai
      POSTGRES_PASSWORD: springai
    ports:
      - "5432:5432"
```

Configuración:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/springai
    username: springai
    password: springai
  ai:
    vectorstore:
      pgvector:
        initialize-schema: true
        dimensions: 768
```

## 9. Alternativas

| Vector store | Fortalezas |
|--------------|------------|
| PGvector | Simplicidad si ya se usa PostgreSQL |
| Redis | Baja latencia y despliegue simple |
| Chroma | Experimentación local |
| Milvus | Escala vectorial dedicada |
| Pinecone | Servicio administrado |
| Weaviate | Motor vectorial con capacidades semánticas |
| Neo4j | Grafos + vectores |

## 10. Buenas prácticas

- Usar el mismo modelo de embeddings para indexar y consultar.
- Guardar metadata de fuente, versión y fecha.
- Ajustar `topK` con evaluación real.
- Dividir documentos antes de vectorizar.
- Crear índices adecuados en producción.
- Reindexar cuando cambie el modelo de embeddings.

---

**Siguiente:** [Módulo 08 — RAG →](08-rag.md)
