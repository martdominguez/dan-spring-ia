# Appendix B — Vector Store Reference Guide

> Quick-start configuration for each vector store provider in Spring AI 2.0.0

---

## PGvector (PostgreSQL — Default for this course)

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-pgvector</artifactId>
</dependency>
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
</dependency>
```

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/springai
    username: springai
    password: springai
  ai:
    vectorstore:
      pgvector:
        index-type: HNSW
        distance-type: COSINE_DISTANCE
        dimensions: 768
        initialize-schema: true
        schema-name: public
        table-name: vector_store
```

```bash
docker compose up -d postgres
```

| Feature | Supported |
|---------|-----------|
| Similarity search | ✅ |
| Metadata filtering | ✅ |
| Batch add | ✅ |
| Delete | ✅ |
| HNSW index | ✅ |
| IVFFLAT index | ✅ |

---

## Redis

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-redis</artifactId>
</dependency>
```

```yaml
spring:
  ai:
    vectorstore:
      redis:
        index: course-index
        prefix: "doc:"
        initialize-schema: true
```

```bash
docker compose up -d redis
# RedisInsight UI at http://localhost:8001
```

---

## Chroma

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-chroma</artifactId>
</dependency>
```

```yaml
spring:
  ai:
    vectorstore:
      chroma:
        client:
          key: admin
        collection-name: course_collection
        initialize-schema: true
```

```bash
docker compose up -d chroma
# Chroma UI at http://localhost:8000
```

---

## Milvus

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-milvus</artifactId>
</dependency>
```

```yaml
spring:
  ai:
    vectorstore:
      milvus:
        client:
          host: localhost
          port: 19530
        database-name: default
        collection-name: course_vectors
        embedding-dimension: 768
        index-type: IVF_FLAT
        metric-type: COSINE
        initialize-schema: true
```

```yaml
# docker-compose addition
services:
  milvus:
    image: milvusdb/milvus:latest
    ports: ["19530:19530", "9091:9091"]
```

---

## Pinecone (Cloud)

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-pinecone</artifactId>
</dependency>
```

```yaml
spring:
  ai:
    vectorstore:
      pinecone:
        api-key: ${PINECONE_API_KEY}
        environment: us-east-1-aws
        project-id: ${PINECONE_PROJECT_ID}
        index-name: course-index
        namespace: default
```

---

## MongoDB Atlas

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-mongodb</artifactId>
</dependency>
```

```yaml
spring:
  data:
    mongodb:
      uri: mongodb://localhost:27017/springai
  ai:
    vectorstore:
      mongodb:
        collection-name: vectors
        vector-index-name: vector_index
        path: embedding
        dimensions: 768
```

---

## Qdrant

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-qdrant</artifactId>
</dependency>
```

```yaml
spring:
  ai:
    vectorstore:
      qdrant:
        host: localhost
        port: 6334
        collection-name: course_collection
        use-tls: false
        initialize-schema: true
```

---

## Weaviate

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-weaviate</artifactId>
</dependency>
```

```yaml
spring:
  ai:
    vectorstore:
      weaviate:
        host: localhost
        port: 8080
        scheme: http
        collection-name: Course
        initialize-schema: true
```

---

## Neo4j

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-neo4j</artifactId>
</dependency>
```

```yaml
spring:
  neo4j:
    uri: bolt://localhost:7687
    authentication:
      username: neo4j
      password: springai
  ai:
    vectorstore:
      neo4j:
        index-name: course_index
        embedding-dimension: 768
        label: Document
        initialize-schema: true
```

---

## Elasticsearch

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-elasticsearch</artifactId>
</dependency>
```

```yaml
spring:
  ai:
    vectorstore:
      elasticsearch:
        uris: http://localhost:9200
        index: course_index
        dimensions: 768
        similarity: cosine
```

---

## Oracle

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-oracle</artifactId>
</dependency>
```

```yaml
spring:
  ai:
    vectorstore:
      oracle:
        index-type: HNSW
        distance: cosine
        dimensions: 768
        initialize-schema: true
```

---

## SimpleVectorStore (In-Memory)

For testing and prototyping — no external database needed:

```java
import org.springframework.ai.vectorstore.SimpleVectorStore;

@Bean
VectorStore vectorStore(EmbeddingModel embeddingModel) {
    return SimpleVectorStore.builder(embeddingModel).build();
}
```

---

## Feature Matrix

| Vector Store | Similarity Search | Metadata Filter | Batch Add | Delete | HNSW | IVF |
|-------------|------------------|----------------|-----------|--------|------|-----|
| PGvector | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Redis | ✅ | ✅ | ✅ | ✅ | ✅ | ❌ |
| Chroma | ✅ | ✅ | ✅ | ✅ | ✅ | ❌ |
| Milvus | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Pinecone | ✅ | ✅ | ✅ | ✅ | ✅ | ❌ |
| MongoDB | ✅ | ✅ | ✅ | ✅ | ✅ | ❌ |
| Qdrant | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Weaviate | ✅ | ✅ | ✅ | ✅ | ✅ | ❌ |
| Neo4j | ✅ | ✅ | ✅ | ✅ | ✅ | ❌ |
| Elasticsearch | ✅ | ✅ | ✅ | ✅ | ✅ | ❌ |
| Oracle | ✅ | ✅ | ✅ | ✅ | ✅ | ❌ |
| Simple (in-memory) | ✅ | ❌ | ✅ | ✅ | ❌ | ❌ |

---

## Similarity Metrics Reference

| Metric | PGvector Operator | Use When |
|--------|-----------------|---------|
| Cosine | `<=>` | Default; text embeddings |
| L2 (Euclidean) | `<->` | When magnitude matters |
| Inner Product | `<#>` | Normalized vectors, fast |

---

[← Appendix A](appendix-a-providers.md) · [Appendix C →](appendix-c-glossary.md) · [Back to INDEX](INDEX.md)